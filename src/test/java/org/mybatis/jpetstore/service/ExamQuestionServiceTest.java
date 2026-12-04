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
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.ExamPolicy;
import org.mybatis.jpetstore.domain.ExamQuestion;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionStatus;
import org.mybatis.jpetstore.domain.QuestionType;
import org.mybatis.jpetstore.domain.RiskLevel;
import org.mybatis.jpetstore.mapper.QuestionMapper;

@ExtendWith(MockitoExtension.class)
class ExamQuestionServiceTest {

  @Mock
  private QuestionMapper questionMapper;

  @InjectMocks
  private ExamQuestionService service;

  @Test
  void prefersUnseenQuestionsThenTheOldestOnes() {
    List<Question> bank = new ArrayList<>();
    bank.add(question(11, KnowledgeArea.ENVIRONMENT));
    bank.add(question(12, KnowledgeArea.ENVIRONMENT));
    bank.add(question(13, KnowledgeArea.ENVIRONMENT));
    bank.add(question(21, KnowledgeArea.DAILY_CARE));
    bank.add(essay(31, KnowledgeArea.LONG_ABSENCE));
    bank.add(question(41, KnowledgeArea.RESPONSIBILITY));
    bank.add(question(42, KnowledgeArea.RESPONSIBILITY));
    when(questionMapper.getPublishedQuestionListByProduct("P-1")).thenReturn(bank);
    Map<Long, Date> lastUsed = Map.of(11L, new Date(1_000), 12L, new Date(2_000));

    List<ExamQuestion> exam = service.compose(policy(RiskLevel.NORMAL), knowledge(), lastUsed);

    assertThat(exam).filteredOn(q -> q.getArea() == KnowledgeArea.ENVIRONMENT).extracting(ExamQuestion::getQuestionId)
        .containsExactly(13L, 11L);
    assertThat(exam.stream().mapToInt(ExamQuestion::getPoints).sum()).isEqualTo(100);
  }

  @Test
  void normalExamHasExactlyOneEssay() {
    when(questionMapper.getPublishedQuestionListByProduct("P-1")).thenReturn(bankWithEssays());

    for (int i = 0; i < 20; i++) {
      List<ExamQuestion> exam = service.compose(policy(RiskLevel.NORMAL), knowledge(), Map.of());
      assertThat(exam).filteredOn(q -> q.getType() == QuestionType.ESSAY).hasSize(1);
      assertThat(exam.stream().mapToInt(ExamQuestion::getPoints).sum()).isEqualTo(100);
    }
  }

  @Test
  void cautionExamHasOneEssayInResponsibility() {
    when(questionMapper.getPublishedQuestionListByProduct("P-1")).thenReturn(bankWithEssays());

    for (int i = 0; i < 20; i++) {
      List<ExamQuestion> exam = service.compose(policy(RiskLevel.CAUTION), knowledge(), Map.of());
      assertThat(exam).filteredOn(q -> q.getType() == QuestionType.ESSAY).singleElement()
          .satisfies(q -> assertThat(q.getArea()).isEqualTo(KnowledgeArea.RESPONSIBILITY));
      assertThat(exam).filteredOn(q -> q.getArea() == KnowledgeArea.RESPONSIBILITY).hasSize(3);
    }
  }

  @Test
  void highRiskExamHasOneResponsibilityEssayAndOneOtherEssay() {
    when(questionMapper.getPublishedQuestionListByProduct("P-1")).thenReturn(bankWithEssays());

    for (int i = 0; i < 20; i++) {
      List<ExamQuestion> exam = service.compose(policy(RiskLevel.HIGH_RISK), knowledge(), Map.of());
      List<ExamQuestion> essays = exam.stream().filter(q -> q.getType() == QuestionType.ESSAY).toList();
      assertThat(essays).hasSize(2);
      assertThat(essays).filteredOn(q -> q.getArea() == KnowledgeArea.RESPONSIBILITY).hasSize(1);
      assertThat(exam).filteredOn(q -> q.getArea() == KnowledgeArea.RESPONSIBILITY).hasSize(4);
    }
  }

  @Test
  void missingEssayStopsTheExam() {
    List<Question> bank = new ArrayList<>();
    for (KnowledgeArea area : KnowledgeArea.values()) {
      bank.add(question(area.ordinal() * 10 + 1, area));
      bank.add(question(area.ordinal() * 10 + 2, area));
    }
    when(questionMapper.getPublishedQuestionListByProduct("P-1")).thenReturn(bank);

    assertThatThrownBy(() -> service.compose(policy(RiskLevel.NORMAL), knowledge(), Map.of()))
        .isInstanceOf(IllegalStateException.class).hasMessageContaining("서술형");
  }

  @Test
  void listsEveryShortageAtOnce() {
    List<Question> bank = new ArrayList<>();
    bank.add(question(1, KnowledgeArea.ENVIRONMENT));
    bank.add(question(2, KnowledgeArea.RESPONSIBILITY));
    when(questionMapper.getPublishedQuestionListByProduct("P-1")).thenReturn(bank);

    assertThat(service.getShortages(policy(RiskLevel.CAUTION), knowledge())).containsExactly("책임구매: 2개 · 서술형 1개",
        "일상 관리: 1개", "장기 부재 대응: 1개");
    assertThat(service.getShortages(policy(RiskLevel.NORMAL), knowledge())).containsExactly("책임구매: 1개", "일상 관리: 1개",
        "장기 부재 대응: 1개", "전체 분야: 서술형 1개");
    assertThat(service.getShortages(policy(RiskLevel.HIGH_RISK), knowledge())).containsExactly("책임구매: 3개 · 서술형 1개",
        "일상 관리: 1개", "장기 부재 대응: 1개", "책임구매 외 분야: 서술형 1개");
  }

  @Test
  void noShortageWhenTheBankIsEnough() {
    when(questionMapper.getPublishedQuestionListByProduct("P-1")).thenReturn(bankWithEssays());

    for (RiskLevel risk : RiskLevel.values()) {
      assertThat(service.getShortages(policy(risk), knowledge())).isEmpty();
    }
  }

  private static List<Question> bankWithEssays() {
    List<Question> bank = new ArrayList<>();
    long id = 1;
    for (KnowledgeArea area : KnowledgeArea.values()) {
      for (int i = 0; i < 4; i++) {
        bank.add(question(id++, area));
      }
      bank.add(essay(id++, area));
      bank.add(essay(id++, area));
    }
    return bank;
  }

  private static ExamPolicy policy(RiskLevel risk) {
    ExamPolicy policy = new ExamPolicy();
    policy.setProductId("P-1");
    policy.setRiskLevel(risk);
    policy.setPassScore(80);
    return policy;
  }

  private static Question essay(long id, KnowledgeArea area) {
    Question question = question(id, area);
    question.setType(QuestionType.ESSAY);
    question.setAnswer(List.of("reference answer"));
    question.setKeyConcepts(List.of("concept"));
    return question;
  }

  private static List<Knowledge> knowledge() {
    List<Knowledge> list = new ArrayList<>();
    long id = 1;
    for (KnowledgeArea area : KnowledgeArea.values()) {
      Knowledge knowledge = new Knowledge();
      knowledge.setKnowledgeId(id++);
      knowledge.setProductId("P-1");
      knowledge.setArea(area);
      knowledge.setVerified(true);
      knowledge.setKeyConcepts(List.of("concept"));
      list.add(knowledge);
    }
    return list;
  }

  private static Question question(long id, KnowledgeArea area) {
    Question question = new Question();
    question.setQuestionId(id);
    question.setProductId("P-1");
    question.setKnowledgeId((long) area.ordinal() + 1);
    question.setArea(area);
    question.setType(QuestionType.OX);
    question.setDifficulty(Difficulty.EASY);
    question.setPoints(10);
    question.setQuestion("question " + id);
    question.setAnswer(List.of("O"));
    question.setStatus(QuestionStatus.PUBLISHED);
    return question;
  }

}
