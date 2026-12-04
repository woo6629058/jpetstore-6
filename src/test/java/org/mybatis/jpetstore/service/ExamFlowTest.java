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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Exam;
import org.mybatis.jpetstore.domain.ExamQuestion;
import org.mybatis.jpetstore.domain.ExamResult;
import org.mybatis.jpetstore.domain.ExamStatus;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.QuestionType;
import org.mybatis.jpetstore.mapper.MapperTestContext;
import org.mybatis.jpetstore.service.ai.AiClient;
import org.mybatis.jpetstore.service.ai.EssayGradingResult;
import org.mybatis.jpetstore.service.ai.MockAiClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.server.ResponseStatusException;

/** Exercises the real mappers, transactions and mock AI against the test-only in-memory database. */
@SpringJUnitConfig(ExamFlowTest.Config.class)
class ExamFlowTest {

  @Configuration
  @EnableTransactionManagement
  @Import({ MapperTestContext.class, StudyService.class, ExamQuestionService.class, ExamService.class,
      GradingService.class })
  static class Config {
    @Bean
    AiClient aiClient() {
      return spy(new MockAiClient());
    }
  }

  @Autowired
  private StudyService studyService;
  @Autowired
  private ExamService examService;
  @Autowired
  private GradingService gradingService;
  @Autowired
  private JdbcTemplate jdbc;
  @Autowired
  private AiClient aiClient;

  @BeforeEach
  void cleanExams() {
    for (String table : List.of("pet_certificate", "pet_answer", "pet_exam_question", "pet_exam", "pet_study_log")) {
      jdbc.update("DELETE FROM " + table);
    }
    jdbc.update("DELETE FROM pet_question WHERE question_id IN (9001,9002)");
    jdbc.update("UPDATE pet_exam_policy SET risk_level='NORMAL', pass_score=80, "
        + "area_weights='ENVIRONMENT:25|DAILY_CARE:25|LONG_ABSENCE:25|RESPONSIBILITY:25' WHERE productid='FI-FW-02'");
    jdbc.update("UPDATE pet_question SET status='PUBLISHED' WHERE question_id <= 8");
    jdbc.update("UPDATE pet_knowledge SET verified=TRUE WHERE productid='FI-FW-02'");
    // FL-DSH-01 stands for a product without verified knowledge
    jdbc.update("UPDATE pet_knowledge SET verified=FALSE WHERE productid='FL-DSH-01'");
    reset(aiClient);
  }

  @Test
  void requiresStudyAndRecordsItIdempotently() {
    assertThatThrownBy(() -> examService.start("j2ee", "FI-FW-02")).isInstanceOf(IllegalStateException.class);
    studyService.completeStudy("j2ee", "FI-FW-02");
    studyService.completeStudy("j2ee", "FI-FW-02");
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM pet_study_log", Integer.class)).isEqualTo(1);
    assertThat(studyService.isExamProduct("FL-DSH-01")).isFalse();
  }

  @Test
  void startsOneExamWithFourAreasAndOneHundredPoints() {
    Exam exam = start();
    assertThat(examService.start("j2ee", "FI-FW-02").getExamId()).isEqualTo(exam.getExamId());
    List<ExamQuestion> questions = examService.getQuestions("j2ee", exam.getExamId());
    assertThat(questions).hasSize(7);
    assertThat(questions).filteredOn(q -> q.getType() == QuestionType.ESSAY).hasSize(1);
    assertThat(questions.stream().mapToInt(ExamQuestion::getPoints).sum()).isEqualTo(100);
    assertThat(questions).extracting(ExamQuestion::getArea).contains(KnowledgeArea.values());
    assertThat(questions).allMatch(q -> q.getQuestionId() != 9L);
  }

  @Test
  void passingSubmissionUsesSnapshotsAndCannotBeResubmitted() {
    Exam exam = start();
    Map<String, String> answers = correctAnswers(exam);
    jdbc.update("UPDATE pet_question SET status='RETIRED' WHERE productid='FI-FW-02'");
    examService.submit("j2ee", exam.getExamId(), answers);
    Exam graded = gradingService.grade("j2ee", exam.getExamId());
    assertThat(graded.getResult()).isEqualTo(ExamResult.PASS);
    assertThat(graded.getTotalScore()).isEqualTo(100);
    assertThat(graded.getRetryAvailableAt()).isNull();
    examService.submit("j2ee", exam.getExamId(), Map.of());
    gradingService.grade("j2ee", exam.getExamId());
    assertThat(examService.getAnswers("j2ee", exam.getExamId())).hasSize(7);
    verify(aiClient, times(1)).gradeEssay(any());
    assertThatThrownBy(() -> examService.start("j2ee", "FI-FW-02")).isInstanceOf(IllegalStateException.class);
  }

  @Test
  void invalidSubmissionRollsBackAllAnswers() {
    Exam exam = start();
    Map<String, String> answers = correctAnswers(exam);
    ExamQuestion last = examService.getQuestions("j2ee", exam.getExamId()).get(6);
    answers.remove("answer_" + last.getExamQuestionId());
    assertThatThrownBy(() -> examService.submit("j2ee", exam.getExamId(), answers))
        .isInstanceOf(IllegalStateException.class);
    assertThat(examService.getAnswers("j2ee", exam.getExamId())).isEmpty();
    assertThat(examService.getOwnedExam("j2ee", exam.getExamId()).getStatus()).isEqualTo(ExamStatus.READY);
  }

  @Test
  void preservesAnswersDuringAiFailureAndSupportsRegrading() {
    Exam exam = start();
    examService.submit("j2ee", exam.getExamId(), correctAnswers(exam));
    doThrow(new IllegalStateException("AI unavailable")).when(aiClient).gradeEssay(any());
    Exam pending = gradingService.grade("j2ee", exam.getExamId());
    assertThat(pending.getStatus()).isEqualTo(ExamStatus.GRADING_PENDING);
    assertThat(pending.getResult()).isNull();
    assertThat(examService.getAnswers("j2ee", exam.getExamId())).hasSize(7);
    assertThat(examService.start("j2ee", "FI-FW-02").getExamId()).isEqualTo(exam.getExamId());
    reset(aiClient);
    assertThat(gradingService.grade("j2ee", exam.getExamId()).getResult()).isEqualTo(ExamResult.PASS);
  }

  @Test
  void failureWaitsThreeDaysFromSubmissionAndThenAllowsNewExam() {
    Exam exam = start();
    Map<String, String> answers = correctAnswers(exam);
    for (ExamQuestion question : examService.getQuestions("j2ee", exam.getExamId())) {
      answers.put("answer_" + question.getExamQuestionId(), switch (question.getType()) {
        case MULTIPLE_CHOICE -> "1".equals(question.getAnswer().get(0)) ? "2" : "1";
        case OX -> "O".equals(question.getAnswer().get(0)) ? "X" : "O";
        default -> "모르겠습니다";
      });
    }
    examService.submit("j2ee", exam.getExamId(), answers);
    Exam failed = gradingService.grade("j2ee", exam.getExamId());
    assertThat(failed.getResult()).isEqualTo(ExamResult.FAIL);
    assertThat(failed.getTotalScore()).isZero();
    assertThat(failed.getRetryAvailableAt().getTime() - failed.getSubmittedAt().getTime())
        .isEqualTo(Duration.ofDays(3).toMillis());
    assertThatThrownBy(() -> examService.start("j2ee", "FI-FW-02")).isInstanceOf(IllegalStateException.class);
    jdbc.update("UPDATE pet_exam SET retry_available_at=? WHERE exam_id=?", new Date(0), exam.getExamId());
    assertThat(examService.start("j2ee", "FI-FW-02").getExamId()).isNotEqualTo(exam.getExamId());
  }

  @Test
  void rejectsOtherMembersExamAccessAndSubmission() {
    Exam exam = start();
    assertThatThrownBy(() -> examService.getQuestions("ACID", exam.getExamId()))
        .isInstanceOf(ResponseStatusException.class);
    assertThatThrownBy(() -> examService.submit("ACID", exam.getExamId(), Map.of()))
        .isInstanceOf(ResponseStatusException.class);
    assertThatThrownBy(() -> gradingService.grade("ACID", exam.getExamId()))
        .isInstanceOf(ResponseStatusException.class);
  }

  @Test
  void concurrentStartsCreateOnlyOneExam() throws Exception {
    studyService.completeStudy("j2ee", "FI-FW-02");
    var executor = Executors.newFixedThreadPool(2);
    try {
      Callable<Long> start = () -> examService.start("j2ee", "FI-FW-02").getExamId();
      var results = executor.invokeAll(List.of(start, start), 10, TimeUnit.SECONDS);
      assertThat(results.get(0).get()).isEqualTo(results.get(1).get());
      assertThat(examService.getHistory("j2ee", "FI-FW-02")).hasSize(1);
    } finally {
      executor.shutdownNow();
    }
  }

  @Test
  void policyChangesDoNotChangeExistingPassScore() {
    Exam exam = start();
    jdbc.update(
        "UPDATE pet_exam_policy SET risk_level='CAUTION', pass_score=85, area_weights=NULL WHERE productid='FI-FW-02'");
    assertThat(examService.getOwnedExam("j2ee", exam.getExamId()).getPassScore()).isEqualTo(80);
    addResponsibilityQuestions();
    studyService.completeStudy("ACID", "FI-FW-02");
    Exam caution = examService.start("ACID", "FI-FW-02");
    assertThat(caution.getPassScore()).isEqualTo(85);
    assertThat(examService.getQuestions("ACID", caution.getExamId()).stream()
        .filter(q -> q.getArea() == KnowledgeArea.RESPONSIBILITY).mapToInt(ExamQuestion::getPoints).sum())
            .isEqualTo(31);
    assertThat(examService.getQuestions("ACID", caution.getExamId()))
        .filteredOn(q -> q.getArea() == KnowledgeArea.RESPONSIBILITY).hasSize(3);
    assertThat(jdbc.queryForObject("SELECT pass_score FROM pet_exam_policy WHERE productid='FI-FW-02'", Integer.class))
        .isEqualTo(85);
  }

  @Test
  void passScoreComesFromPolicySetting() {
    jdbc.update("UPDATE pet_exam_policy SET pass_score=70 WHERE productid='FI-FW-02'");
    assertThat(studyService.getPolicy("FI-FW-02").getPassScore()).isEqualTo(70);
    assertThat(start().getPassScore()).isEqualTo(70);
  }

  @Test
  void missingHighRiskEssayRejectsStartWithoutLeavingExam() {
    addResponsibilityQuestions();
    jdbc.update("UPDATE pet_question SET type='OX', answer='X', key_concepts=NULL WHERE question_id=9001");
    studyService.completeStudy("j2ee", "FI-FW-02");
    jdbc.update(
        "UPDATE pet_exam_policy SET risk_level='HIGH_RISK', pass_score=90, area_weights=NULL WHERE productid='FI-FW-02'");
    assertThatThrownBy(() -> examService.start("j2ee", "FI-FW-02")).isInstanceOf(IllegalStateException.class);
    assertThat(examService.getHistory("j2ee", "FI-FW-02")).isEmpty();
  }

  @Test
  void highRiskExamRequiresAnEssayAndFortyResponsibilityPoints() {
    addResponsibilityQuestions();
    jdbc.update(
        "UPDATE pet_exam_policy SET risk_level='HIGH_RISK', pass_score=90, area_weights=NULL WHERE productid='FI-FW-02'");
    Exam exam = start();
    List<ExamQuestion> questions = examService.getQuestions("j2ee", exam.getExamId());
    assertThat(exam.getPassScore()).isEqualTo(90);
    assertThat(questions).hasSize(9);
    assertThat(questions).filteredOn(q -> q.getType() == QuestionType.ESSAY).hasSize(2);
    assertThat(questions).filteredOn(q -> q.getArea() == KnowledgeArea.RESPONSIBILITY).hasSize(4);
    assertThat(questions.stream().mapToInt(ExamQuestion::getPoints).sum()).isEqualTo(100);
    examService.submit("j2ee", exam.getExamId(), correctAnswers(exam));
    assertThat(gradingService.grade("j2ee", exam.getExamId()).getTotalScore()).isEqualTo(100);
    assertThat(questions.stream().filter(q -> q.getArea() == KnowledgeArea.RESPONSIBILITY)
        .mapToInt(ExamQuestion::getPoints).sum()).isEqualTo(40);
    assertThat(questions)
        .anyMatch(q -> q.getArea() == KnowledgeArea.RESPONSIBILITY && q.getType() == QuestionType.ESSAY);
  }

  @Test
  void invalidAiScoreIsNotStored() {
    Exam exam = start();
    examService.submit("j2ee", exam.getExamId(), correctAnswers(exam));
    EssayGradingResult invalid = new EssayGradingResult();
    invalid.setScore(999);
    doReturn(invalid).when(aiClient).gradeEssay(any());
    assertThat(gradingService.grade("j2ee", exam.getExamId()).getStatus()).isEqualTo(ExamStatus.GRADING_PENDING);
    for (ExamQuestion question : examService.getQuestions("j2ee", exam.getExamId())) {
      if (question.getType() == QuestionType.ESSAY) {
        assertThat(examService.getAnswers("j2ee", exam.getExamId()).stream()
            .filter(a -> a.getExamQuestionId().equals(question.getExamQuestionId())).findFirst().orElseThrow()
            .getScore()).isNull();
      }
    }
  }

  @Test
  void cautionRequiresThreePublishedResponsibilityQuestions() {
    jdbc.update("UPDATE pet_exam_policy SET risk_level='CAUTION', pass_score=85 WHERE productid='FI-FW-02'");
    assertThat(studyService.getPolicy("FI-FW-02").getPassScore()).isEqualTo(85);
    assertThatThrownBy(this::start).isInstanceOf(IllegalStateException.class).hasMessageContaining("책임구매");
    assertThat(examService.getHistory("j2ee", "FI-FW-02")).isEmpty();
  }

  @Test
  void highRiskRequiresFourPublishedResponsibilityQuestionsEvenWithEssay() {
    addResponsibilityQuestions();
    jdbc.update("UPDATE pet_question SET status='DRAFT' WHERE question_id=9002");
    jdbc.update(
        "UPDATE pet_exam_policy SET risk_level='HIGH_RISK', pass_score=90, area_weights=NULL WHERE productid='FI-FW-02'");
    assertThatThrownBy(this::start).isInstanceOf(IllegalStateException.class).hasMessageContaining("책임구매");
    assertThat(examService.getHistory("j2ee", "FI-FW-02")).isEmpty();
  }

  @Test
  void preparationChecksDoNotCreateRecordsAndCannotBypassMissingKnowledge() {
    assertThat(examService.getPreparationIssue("FI-FW-02")).isEmpty();
    assertThat(examService.getPreparationIssue("FL-DSH-01")).isNotBlank();
    assertThatThrownBy(() -> studyService.completeStudy("j2ee", "FL-DSH-01")).isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(() -> examService.start("j2ee", "FL-DSH-01")).isInstanceOf(IllegalStateException.class);
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM pet_exam", Integer.class)).isZero();
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM pet_study_log", Integer.class)).isZero();
    jdbc.update("UPDATE pet_question SET status='RETIRED' WHERE question_id=7");
    assertThat(examService.getPreparationIssue("FI-FW-02")).contains("책임구매");
  }

  @Test
  void goldfishResetDeletesOnlyOwnExamDataAndKeepsStudyCompletion() {
    Exam exam = start();
    examService.submit("j2ee", exam.getExamId(), correctAnswers(exam));
    gradingService.grade("j2ee", exam.getExamId());
    studyService.completeStudy("ACID", "FI-FW-02");
    Exam otherMember = examService.start("ACID", "FI-FW-02");
    jdbc.update("INSERT INTO pet_exam (userid,productid,status,pass_score,started_at) "
        + "VALUES ('j2ee','K9-DL-01','DONE',80,CURRENT_TIMESTAMP)");

    examService.resetGoldfishResults("j2ee");

    assertThat(examService.getHistory("j2ee", "FI-FW-02")).isEmpty();
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM pet_answer", Integer.class)).isZero();
    assertThat(
        jdbc.queryForObject("SELECT COUNT(*) FROM pet_exam_question WHERE exam_id=?", Integer.class, exam.getExamId()))
            .isZero();
    assertThat(examService.getOwnedExam("ACID", otherMember.getExamId())).isNotNull();
    assertThat(examService.getHistory("j2ee", "K9-DL-01")).hasSize(1);
    assertThat(studyService.getStudyLog("j2ee", "FI-FW-02")).isNotNull();
    assertThat(examService.getBlockReason("j2ee", "FI-FW-02")).isEmpty();
    assertThat(examService.start("j2ee", "FI-FW-02").getExamId()).isNotEqualTo(exam.getExamId());
  }

  @Test
  void goldfishResetRejectsAnExamWaitingForGrading() {
    Exam exam = start();
    examService.submit("j2ee", exam.getExamId(), correctAnswers(exam));
    assertThatThrownBy(() -> examService.resetGoldfishResults("j2ee")).isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("채점 중");
    assertThat(examService.getOwnedExam("j2ee", exam.getExamId()).getStatus()).isEqualTo(ExamStatus.SUBMITTED);
    assertThat(examService.getQuestions("j2ee", exam.getExamId())).isNotEmpty();
  }

  @Test
  void goldfishResetAlsoCancelsAnUnsubmittedExam() {
    Exam exam = start();
    examService.resetGoldfishResults("j2ee");
    assertThat(examService.getHistory("j2ee", "FI-FW-02")).isEmpty();
    assertThat(
        jdbc.queryForObject("SELECT COUNT(*) FROM pet_exam_question WHERE exam_id=?", Integer.class, exam.getExamId()))
            .isZero();
    assertThat(studyService.getStudyLog("j2ee", "FI-FW-02")).isNotNull();
  }

  @Test
  void goldfishResetProtectsIssuedCertificates() {
    Exam exam = start();
    examService.submit("j2ee", exam.getExamId(), correctAnswers(exam));
    gradingService.grade("j2ee", exam.getExamId());
    jdbc.update("INSERT INTO pet_certificate (cert_no,exam_id,userid,productid,score,issued_at) "
        + "VALUES ('RESET-TEST',?,'j2ee','FI-FW-02',100,CURRENT_TIMESTAMP)", exam.getExamId());
    assertThatThrownBy(() -> examService.resetGoldfishResults("j2ee")).isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("인증서");
    assertThat(examService.getHistory("j2ee", "FI-FW-02")).hasSize(1);
    assertThat(examService.getAnswers("j2ee", exam.getExamId())).isNotEmpty();
  }

  private void addResponsibilityQuestions() {
    jdbc.update(
        "INSERT INTO pet_question (question_id,productid,knowledge_id,area,type,difficulty,points,question,answer,"
            + "key_concepts,status,source_type,created_at) VALUES (9001,'FI-FW-02',4,'RESPONSIBILITY','ESSAY','NORMAL',15,"
            + "'입양 전 책임을 설명하시오','오래 살고 크게 자라므로 성장에 맞는 수조를 준비한다',"
            + "'수명 10~15년|성체 크기 약 25~30cm|성장에 따른 수조 교체','PUBLISHED','MANUAL',CURRENT_TIMESTAMP)");
    jdbc.update("INSERT INTO pet_question (question_id,productid,knowledge_id,area,type,difficulty,points,question,"
        + "answer,status,source_type,created_at) SELECT 9002,productid,knowledge_id,area,type,difficulty,points,"
        + "'책임 있는 재분양이 필요한가?',answer,'PUBLISHED',source_type,CURRENT_TIMESTAMP FROM pet_question WHERE question_id=7");
  }

  private Exam start() {
    studyService.completeStudy("j2ee", "FI-FW-02");
    return examService.start("j2ee", "FI-FW-02");
  }

  private Map<String, String> correctAnswers(Exam exam) {
    Map<String, String> answers = new HashMap<>();
    for (ExamQuestion question : examService.getQuestions("j2ee", exam.getExamId())) {
      String value = question.getType() == QuestionType.ESSAY ? String.join(" ", question.getKeyConcepts())
          : question.getAnswer().get(0);
      answers.put("answer_" + question.getExamQuestionId(), value);
    }
    return answers;
  }
}
