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
package org.mybatis.jpetstore.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mybatis.jpetstore.domain.Answer;
import org.mybatis.jpetstore.domain.Certificate;
import org.mybatis.jpetstore.domain.Exam;
import org.mybatis.jpetstore.domain.ExamQuestion;
import org.mybatis.jpetstore.domain.ExamResult;
import org.mybatis.jpetstore.domain.ExamStatus;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.RiskLevel;
import org.mybatis.jpetstore.domain.StudyLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tests the exam tables together: study log, exam, question snapshot, answer, certificate and policy.
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = MapperTestContext.class)
@Transactional
class ExamMapperTest {

  @Autowired
  private StudyLogMapper studyLogMapper;
  @Autowired
  private ExamMapper examMapper;
  @Autowired
  private ExamQuestionMapper examQuestionMapper;
  @Autowired
  private AnswerMapper answerMapper;
  @Autowired
  private CertificateMapper certificateMapper;
  @Autowired
  private ExamPolicyMapper examPolicyMapper;
  @Autowired
  private QuestionMapper questionMapper;

  @Test
  void studyLog() {
    StudyLog log = new StudyLog();
    log.setUserId("j2ee");
    log.setProductId("FI-FW-02");
    log.setCompletedAt(new Date());

    studyLogMapper.insertStudyLog(log);

    assertThat(studyLogMapper.getStudyLog("j2ee", "FI-FW-02")).isNotNull();
    assertThat(studyLogMapper.getStudyLog("ACID", "FI-FW-02")).isNull();
  }

  @Test
  void examFlow() {
    // start an exam
    Exam exam = new Exam();
    exam.setUserId("j2ee");
    exam.setProductId("FI-FW-02");
    exam.setStatus(ExamStatus.READY);
    exam.setPassScore(80);
    exam.setStartedAt(new Date());
    examMapper.insertExam(exam);
    assertThat(exam.getExamId()).isNotNull();

    // save a snapshot of a published question
    Question original = questionMapper.getQuestion(1);
    ExamQuestion examQuestion = new ExamQuestion();
    examQuestion.setExamId(exam.getExamId());
    examQuestion.setQuestionId(original.getQuestionId());
    examQuestion.setSeq(1);
    examQuestion.setKnowledgeId(original.getKnowledgeId());
    examQuestion.setArea(original.getArea());
    examQuestion.setType(original.getType());
    examQuestion.setQuestion(original.getQuestion());
    examQuestion.setOptions(original.getOptions());
    examQuestion.setAnswer(original.getAnswer());
    examQuestion.setDifficulty(original.getDifficulty());
    examQuestion.setPoints(original.getPoints());
    examQuestionMapper.insertExamQuestion(examQuestion);

    // answer and grade
    Answer answer = new Answer();
    answer.setExamQuestionId(examQuestion.getExamQuestionId());
    answer.setUserAnswer("2");
    answerMapper.insertAnswer(answer);
    answer.setCorrect(true);
    answer.setScore(15);
    answerMapper.updateAnswer(answer);

    // submit and issue a certificate
    exam.setStatus(ExamStatus.DONE);
    exam.setTotalScore(90);
    exam.setResult(ExamResult.PASS);
    exam.setSubmittedAt(new Date());
    examMapper.updateExam(exam);
    Certificate certificate = new Certificate();
    certificate.setCertNo("PL-20261130-0001");
    certificate.setExamId(exam.getExamId());
    certificate.setUserId("j2ee");
    certificate.setProductId("FI-FW-02");
    certificate.setScore(90);
    certificate.setIssuedAt(new Date());
    certificateMapper.insertCertificate(certificate);

    List<ExamQuestion> questions = examQuestionMapper.getExamQuestionListByExam(exam.getExamId());
    assertThat(questions).hasSize(1);
    assertThat(questions.get(0).getOptions()).isEqualTo(original.getOptions());
    List<Answer> answers = answerMapper.getAnswerListByExam(exam.getExamId());
    assertThat(answers).hasSize(1);
    assertThat(answers.get(0).getScore()).isEqualTo(15);
    assertThat(answers.get(0).getCorrect()).isTrue();
    Exam saved = examMapper.getExam(exam.getExamId());
    assertThat(saved.getResult()).isEqualTo(ExamResult.PASS);
    assertThat(examMapper.getExamListByUserAndProduct("j2ee", "FI-FW-02")).hasSize(1);
    assertThat(certificateMapper.getCertificateByUserAndProduct("j2ee", "FI-FW-02").getCertNo())
        .isEqualTo("PL-20261130-0001");
    assertThat(certificateMapper.getCertificateByCertNo("PL-20261130-0001").getExamId()).isEqualTo(exam.getExamId());
    assertThat(certificateMapper.getCertificateByUserAndProduct("ACID", "FI-FW-02")).isNull();
  }

  @Test
  void examPolicy() {
    assertThat(examPolicyMapper.getExamPolicy("FI-FW-02").getRiskLevel()).isEqualTo(RiskLevel.NORMAL);
    assertThat(examPolicyMapper.getExamPolicy("FI-SW-01")).isNull();
  }

}
