/*
 *    Copyright 2010-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.jpetstore.service;

import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mybatis.jpetstore.domain.Answer;
import org.mybatis.jpetstore.domain.Exam;
import org.mybatis.jpetstore.domain.ExamPolicy;
import org.mybatis.jpetstore.domain.ExamQuestion;
import org.mybatis.jpetstore.domain.ExamResult;
import org.mybatis.jpetstore.domain.ExamStatus;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.QuestionType;
import org.mybatis.jpetstore.domain.QuestionUsage;
import org.mybatis.jpetstore.mapper.AnswerMapper;
import org.mybatis.jpetstore.mapper.CertificateMapper;
import org.mybatis.jpetstore.mapper.ExamMapper;
import org.mybatis.jpetstore.mapper.ExamQuestionMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Creates immutable exams and commits submitted answers before external grading. */
@Service
public class ExamService {

  private final ExamMapper examMapper;
  private final ExamQuestionMapper questionMapper;
  private final AnswerMapper answerMapper;
  private final CertificateMapper certificateMapper;
  private final StudyService studyService;
  private final ExamQuestionService questionService;
  private final int retryDays;

  public ExamService(ExamMapper examMapper, ExamQuestionMapper questionMapper, AnswerMapper answerMapper,
      CertificateMapper certificateMapper, StudyService studyService, ExamQuestionService questionService,
      @Value("${pet.exam.retry-days:3}") int retryDays) {
    if (retryDays < 0) {
      throw new IllegalArgumentException("재응시 대기 일수는 음수일 수 없습니다.");
    }
    this.examMapper = examMapper;
    this.questionMapper = questionMapper;
    this.answerMapper = answerMapper;
    this.certificateMapper = certificateMapper;
    this.studyService = studyService;
    this.questionService = questionService;
    this.retryDays = retryDays;
  }

  public int getRetryDays() {
    return retryDays;
  }

  public String getPreparationIssue(String productId) {
    try {
      studyService.requireExamProduct(productId);
      ExamPolicy policy = studyService.getPolicy(productId);
      List<Knowledge> knowledge = studyService.getKnowledge(productId);
      List<String> shortages = questionService.getShortages(policy, knowledge);
      if (!shortages.isEmpty()) {
        return "발행 문제가 부족합니다.\n" + String.join(", ", shortages);
      }
      questionService.compose(policy, knowledge);
      return "";
    } catch (IllegalStateException exception) {
      return exception.getMessage();
    }
  }

  public List<Exam> getHistory(String userId, String productId) {
    return examMapper.getExamListByUserAndProduct(userId, productId);
  }

  public Exam getActiveExam(String userId, String productId) {
    return getHistory(userId, productId).stream().filter(e -> e.getStatus() != ExamStatus.DONE).findFirst()
        .orElse(null);
  }

  public String getBlockReason(String userId, String productId) {
    if (certificateMapper.getCertificateByUserAndProduct(userId, productId) != null
        || getHistory(userId, productId).stream().anyMatch(e -> e.getResult() == ExamResult.PASS)) {
      return "이미 합격한 상품입니다.";
    }
    for (Exam exam : getHistory(userId, productId)) {
      if (exam.getRetryAvailableAt() != null && exam.getRetryAvailableAt().after(new Date())) {
        return "재응시 가능 일시: " + exam.getRetryAvailableAt().toInstant().atZone(java.time.ZoneId.of("Asia/Seoul"))
            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
      }
    }
    return "";
  }

  @Transactional
  public Exam start(String userId, String productId) {
    examMapper.lockUser(userId);
    Exam active = getActiveExam(userId, productId);
    if (active != null) {
      return active;
    }
    studyService.requireExamProduct(productId);
    String reason = getBlockReason(userId, productId);
    if (!reason.isEmpty()) {
      throw new IllegalStateException(reason);
    }
    if (studyService.getStudyLog(userId, productId) == null) {
      throw new IllegalStateException("학습을 완료한 뒤 시험을 시작해 주세요.");
    }
    ExamPolicy policy = studyService.getPolicy(productId);
    Map<Long, Date> lastUsed = new HashMap<>();
    for (QuestionUsage usage : questionMapper.getQuestionUsageList(userId, productId)) {
      lastUsed.put(usage.getQuestionId(), usage.getLastUsedAt());
    }
    List<ExamQuestion> questions = questionService.compose(policy, studyService.getKnowledge(productId), lastUsed);
    Exam exam = new Exam();
    exam.setUserId(userId);
    exam.setProductId(productId);
    exam.setStatus(ExamStatus.READY);
    exam.setPassScore(policy.getPassScore());
    exam.setStartedAt(new Date());
    examMapper.insertExam(exam);
    for (ExamQuestion question : questions) {
      question.setExamId(exam.getExamId());
      questionMapper.insertExamQuestion(question);
    }
    return exam;
  }

  /** Resets only the member's Goldfish exams outside grading; study completion remains available. */
  @Transactional
  public void resetGoldfishResults(String userId) {
    String productId = "FI-FW-02";
    examMapper.lockUser(userId);
    if (certificateMapper.getCertificateByUserAndProduct(userId, productId) != null) {
      throw new IllegalStateException("인증서가 발급된 시험 결과는 초기화할 수 없습니다.");
    }
    List<Exam> exams = getHistory(userId, productId);
    for (Exam saved : exams) {
      Exam exam = requireOwner(userId, examMapper.getExamForUpdate(saved.getExamId()));
      if (exam.getStatus() != ExamStatus.DONE && exam.getStatus() != ExamStatus.READY) {
        throw new IllegalStateException("채점 중인 시험을 마친 뒤 초기화해 주세요.");
      }
    }
    for (Exam exam : exams) {
      answerMapper.deleteAnswersByExam(exam.getExamId());
      questionMapper.deleteExamQuestionsByExam(exam.getExamId());
      examMapper.deleteExam(exam.getExamId());
    }
  }

  public Exam getOwnedExam(String userId, long examId) {
    return requireOwner(userId, examMapper.getExam(examId));
  }

  public Exam requireOwner(String userId, Exam exam) {
    if (exam == null || !userId.equals(exam.getUserId())) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "시험을 찾을 수 없습니다.");
    }
    return exam;
  }

  public List<ExamQuestion> getQuestions(String userId, long examId) {
    getOwnedExam(userId, examId);
    return questionMapper.getExamQuestionListByExam(examId);
  }

  public List<Answer> getAnswers(String userId, long examId) {
    getOwnedExam(userId, examId);
    return answerMapper.getAnswerListByExam(examId);
  }

  @Transactional
  public Exam submit(String userId, long examId, Map<String, String> submitted) {
    Exam exam = requireOwner(userId, examMapper.getExamForUpdate(examId));
    if (exam.getStatus() != ExamStatus.READY) {
      return exam;
    }
    List<ExamQuestion> questions = questionMapper.getExamQuestionListByExam(examId);
    if (questions.isEmpty()) {
      throw new IllegalStateException("출제된 문제가 없습니다.");
    }
    for (ExamQuestion question : questions) {
      String value = submitted.get("answer_" + question.getExamQuestionId());
      if (value == null || value.isBlank()) {
        throw new IllegalStateException("모든 문제에 답변한 뒤 제출해 주세요.");
      }
      if (value.length() > 4000
          || question.getType() == QuestionType.MULTIPLE_CHOICE && !List.of("1", "2", "3", "4").contains(value)
          || question.getType() == QuestionType.OX && !List.of("O", "X").contains(value)) {
        throw new IllegalStateException("답변 형식을 확인해 주세요. 텍스트 답변은 4,000자까지 입력할 수 있습니다.");
      }
      Answer answer = new Answer();
      answer.setExamQuestionId(question.getExamQuestionId());
      answer.setUserAnswer(value);
      answerMapper.insertAnswer(answer);
    }
    exam.setStatus(ExamStatus.SUBMITTED);
    exam.setSubmittedAt(new Date());
    // Store the retry policy with the submission so a delayed grade uses the original submission time.
    exam.setRetryAvailableAt(Date.from(exam.getSubmittedAt().toInstant().plus(Duration.ofDays(retryDays))));
    examMapper.updateExam(exam);
    return exam;
  }
}
