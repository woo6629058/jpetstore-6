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

import java.text.Normalizer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.mybatis.jpetstore.domain.Answer;
import org.mybatis.jpetstore.domain.Exam;
import org.mybatis.jpetstore.domain.ExamQuestion;
import org.mybatis.jpetstore.domain.ExamResult;
import org.mybatis.jpetstore.domain.ExamStatus;
import org.mybatis.jpetstore.domain.QuestionType;
import org.mybatis.jpetstore.mapper.AnswerMapper;
import org.mybatis.jpetstore.mapper.ExamMapper;
import org.mybatis.jpetstore.mapper.ExamQuestionMapper;
import org.mybatis.jpetstore.service.ai.AiClient;
import org.mybatis.jpetstore.service.ai.EssayGradingRequest;
import org.mybatis.jpetstore.service.ai.EssayGradingResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Grades saved submissions. AI grading runs outside the transaction; saving serializes on the exam row. */
@Service
public class GradingService {

  private final ExamMapper examMapper;
  private final ExamQuestionMapper questionMapper;
  private final AnswerMapper answerMapper;
  private final ExamService examService;
  private final AiClient aiClient;
  private final TransactionTemplate transactionTemplate;

  public GradingService(ExamMapper examMapper, ExamQuestionMapper questionMapper, AnswerMapper answerMapper,
      ExamService examService, AiClient aiClient, PlatformTransactionManager transactionManager) {
    this.examMapper = examMapper;
    this.questionMapper = questionMapper;
    this.answerMapper = answerMapper;
    this.examService = examService;
    this.aiClient = aiClient;
    this.transactionTemplate = new TransactionTemplate(transactionManager);
  }

  /**
   * Grades a submitted exam. Essays are graded by the AI first, outside any DB transaction, so that a slow AI call does
   * not hold a connection or the exam row lock. The scores are then saved in one transaction that locks the exam row.
   *
   * @param userId
   *          the member
   * @param examId
   *          the exam
   *
   * @return the graded exam (GRADING_PENDING if an essay could not be graded)
   */
  public Exam grade(String userId, long examId) {
    Exam exam = examService.requireOwner(userId, examMapper.getExam(examId));
    if (exam.getStatus() == ExamStatus.DONE) {
      return exam;
    }
    if (exam.getStatus() == ExamStatus.READY) {
      throw new IllegalStateException("답변을 먼저 제출해 주세요.");
    }
    Map<Long, EssayGradingResult> essayResults = new HashMap<>();
    for (ExamQuestion question : questionMapper.getExamQuestionListByExam(examId)) {
      if (question.getType() != QuestionType.ESSAY) {
        continue;
      }
      Answer answer = answerMapper.getAnswer(question.getExamQuestionId());
      if (answer != null && answer.getScore() == null) {
        EssayGradingResult result = gradeEssay(question, answer.getUserAnswer());
        if (result != null) {
          essayResults.put(question.getExamQuestionId(), result);
        }
      }
    }
    return transactionTemplate.execute(status -> saveScores(userId, examId, essayResults));
  }

  private Exam saveScores(String userId, long examId, Map<Long, EssayGradingResult> essayResults) {
    Exam exam = examService.requireOwner(userId, examMapper.getExamForUpdate(examId));
    if (exam.getStatus() == ExamStatus.DONE) {
      return exam;
    }
    if (exam.getStatus() == ExamStatus.READY) {
      throw new IllegalStateException("답변을 먼저 제출해 주세요.");
    }
    int total = 0;
    int maxScore = 0;
    boolean pending = false;
    for (ExamQuestion question : questionMapper.getExamQuestionListByExam(examId)) {
      Answer answer = answerMapper.getAnswer(question.getExamQuestionId());
      if (answer == null) {
        throw new IllegalStateException("저장된 답변을 찾을 수 없습니다.");
      }
      maxScore += question.getPoints();
      if (answer.getScore() == null) {
        if (question.getType() == QuestionType.ESSAY) {
          EssayGradingResult result = essayResults.get(question.getExamQuestionId());
          if (result == null) {
            pending = true;
            continue;
          }
          answer.setScore(result.getScore());
          answer.setIncludedConcepts(result.getIncludedConcepts());
          answer.setMissingConcepts(result.getMissingConcepts());
          answer.setOffTopic(result.isOffTopic());
          answer.setFeedback(result.isOffTopic() ? "누락된 필수 개념: " + String.join(", ", result.getMissingConcepts())
              : result.getFeedback());
        } else {
          boolean correct = question.getType() == QuestionType.SHORT_ANSWER
              ? shortAnswerMatches(question.getAnswer(), answer.getUserAnswer())
              : question.getAnswer().stream().anyMatch(a -> normalize(a).equals(normalize(answer.getUserAnswer())));
          answer.setScore(correct ? question.getPoints() : 0);
          answer.setFeedback(correct ? "정답입니다." : question.getExplanation());
        }
        answer.setCorrect(answer.getScore() == question.getPoints());
        answerMapper.updateAnswer(answer);
      }
      total += answer.getScore();
    }
    if (maxScore != 100) {
      throw new IllegalStateException("시험 총점은 100점이어야 합니다.");
    }
    if (pending) {
      exam.setStatus(ExamStatus.GRADING_PENDING);
    } else {
      exam.setTotalScore(total);
      exam.setResult(total >= exam.getPassScore() ? ExamResult.PASS : ExamResult.FAIL);
      exam.setStatus(ExamStatus.DONE);
      if (exam.getResult() == ExamResult.PASS) {
        exam.setRetryAvailableAt(null);
      }
    }
    examMapper.updateExam(exam);
    return exam;
  }

  private EssayGradingResult gradeEssay(ExamQuestion question, String userAnswer) {
    EssayGradingRequest request = new EssayGradingRequest();
    request.setQuestion(question.getQuestion());
    request.setReferenceAnswer(String.join("\n", question.getAnswer()));
    request.setKeyConcepts(question.getKeyConcepts());
    request.setMaxScore(question.getPoints());
    request.setUserAnswer(userAnswer);
    for (int attempt = 0; attempt < 3; attempt++) {
      try {
        EssayGradingResult result = aiClient.gradeEssay(request);
        if (valid(result, question)) {
          return result;
        }
      } catch (RuntimeException exception) {
        // Preserve the committed submission; a failed external grade can be retried from the result screen.
      }
    }
    return null;
  }

  private boolean valid(EssayGradingResult result, ExamQuestion question) {
    if (result == null || result.getScore() < 0 || result.getScore() > question.getPoints()
        || result.isOffTopic() && result.getScore() != 0 || result.getIncludedConcepts() == null
        || result.getMissingConcepts() == null || result.getFeedback() == null) {
      return false;
    }
    Set<String> actual = new HashSet<>(result.getIncludedConcepts());
    if (actual.size() != result.getIncludedConcepts().size()) {
      return false;
    }
    int includedCount = actual.size();
    actual.addAll(result.getMissingConcepts());
    return actual.size() == includedCount + result.getMissingConcepts().size()
        && actual.equals(new HashSet<>(question.getKeyConcepts()));
  }

  /**
   * Short answers also count when the sentence ends with an accepted answer, e.g. "바닷물이 아닌 민물" or "민물입니다" for "민물".
   */
  static boolean shortAnswerMatches(List<String> accepted, String userAnswer) {
    String user = normalize(userAnswer);
    String trimmed = user.replaceAll("[.!?。]+$", "").replaceAll("(입니다|이에요|예요|이다|요)$", "");
    for (String candidate : accepted) {
      String expected = normalize(candidate);
      if (expected.isEmpty()) {
        continue;
      }
      if (user.equals(expected) || trimmed.equals(expected)
          || expected.length() >= 2 && (user.endsWith(expected) || trimmed.endsWith(expected))) {
        return true;
      }
    }
    return false;
  }

  private static String normalize(String value) {
    return value == null ? ""
        : Normalizer.normalize(value, Normalizer.Form.NFKC).replaceAll("[\\s\\p{Z}]+", "").toLowerCase(Locale.ROOT);
  }
}
