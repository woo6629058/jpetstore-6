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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionStatus;
import org.mybatis.jpetstore.domain.QuestionSummary;
import org.mybatis.jpetstore.domain.SourceType;
import org.mybatis.jpetstore.mapper.KnowledgeMapper;
import org.mybatis.jpetstore.mapper.QuestionMapper;

@ExtendWith(MockitoExtension.class)
class QuestionReviewServiceTest {

  @Mock
  private QuestionMapper questionMapper;
  @Mock
  private KnowledgeMapper knowledgeMapper;
  @Mock
  private QuestionValidator questionValidator;
  @Mock
  private ExamService examService;
  @InjectMocks
  private QuestionReviewService service;

  @Test
  void publishDraft() {
    Question question = question(QuestionStatus.DRAFT);
    when(questionMapper.getQuestion(9)).thenReturn(question);
    when(knowledgeMapper.getKnowledge(1L)).thenReturn(knowledge());
    when(questionValidator.validate(eq(question), any(), anyList())).thenReturn(List.of());

    ReviewResult result = service.publish(9, "j2ee");

    assertThat(result.isSuccess()).isTrue();
    ArgumentCaptor<Question> saved = ArgumentCaptor.forClass(Question.class);
    verify(questionMapper).updateQuestionStatus(saved.capture());
    assertThat(saved.getValue().getStatus()).isEqualTo(QuestionStatus.PUBLISHED);
    assertThat(saved.getValue().getReviewedBy()).isEqualTo("j2ee");
    assertThat(saved.getValue().getPublishedAt()).isNotNull();
  }

  @Test
  void invalidDraftIsNotPublished() {
    Question question = question(QuestionStatus.DRAFT);
    when(questionMapper.getQuestion(9)).thenReturn(question);
    when(knowledgeMapper.getKnowledge(1L)).thenReturn(knowledge());
    when(questionValidator.validate(eq(question), any(), anyList())).thenReturn(List.of("오류"));

    ReviewResult result = service.publish(9, "j2ee");

    assertThat(result.getErrors()).containsExactly("오류");
    verify(questionMapper, never()).updateQuestionStatus(any());
  }

  @Test
  void onlyDraftCanBePublishedOrRejected() {
    when(questionMapper.getQuestion(1)).thenReturn(question(QuestionStatus.PUBLISHED));

    assertThat(service.publish(1, "j2ee").getErrors()).containsExactly("검수 대기 상태의 문제만 발행할 수 있습니다.");
    assertThat(service.reject(1, "j2ee", "사유").getErrors()).containsExactly("검수 대기 상태의 문제만 반려할 수 있습니다.");
    verify(questionMapper, never()).updateQuestionStatus(any());
  }

  @Test
  void rejectNeedsReason() {
    assertThat(service.reject(9, "j2ee", " ").getErrors()).containsExactly("반려 사유를 입력해 주세요.");
  }

  @Test
  void retirePublished() {
    when(questionMapper.getQuestion(1)).thenReturn(question(QuestionStatus.PUBLISHED));

    assertThat(service.retire(1, "j2ee").isSuccess()).isTrue();
    ArgumentCaptor<Question> saved = ArgumentCaptor.forClass(Question.class);
    verify(questionMapper).updateQuestionStatus(saved.capture());
    assertThat(saved.getValue().getStatus()).isEqualTo(QuestionStatus.RETIRED);
  }

  @Test
  void publishedQuestionCannotBeEdited() {
    when(questionMapper.getQuestion(1)).thenReturn(question(QuestionStatus.PUBLISHED));

    assertThat(service.updateDraft(1, new Question()).isSuccess()).isFalse();
    verify(questionMapper, never()).updateQuestion(any());
  }

  @Test
  void copyRetiredQuestionAsDraft() {
    when(questionMapper.getQuestion(1)).thenReturn(question(QuestionStatus.RETIRED));

    service.copyAsDraft(1);

    ArgumentCaptor<Question> saved = ArgumentCaptor.forClass(Question.class);
    verify(questionMapper).insertQuestion(saved.capture());
    assertThat(saved.getValue().getStatus()).isEqualTo(QuestionStatus.DRAFT);
    assertThat(saved.getValue().getPublishedAt()).isNull();
  }

  @Test
  void createManualQuestionAsDraft() {
    Question question = question(null);
    when(knowledgeMapper.getKnowledge(1L)).thenReturn(knowledge());
    when(questionValidator.validate(eq(question), any(), anyList())).thenReturn(List.of());

    assertThat(service.createQuestion(question).isSuccess()).isTrue();
    verify(questionMapper).insertQuestion(question);
    assertThat(question.getStatus()).isEqualTo(QuestionStatus.DRAFT);
    assertThat(question.getSourceType()).isEqualTo(SourceType.MANUAL);
    assertThat(question.getArea()).isEqualTo(KnowledgeArea.DAILY_CARE);
  }

  @Test
  void coverageGroupsAreasByProduct() {
    when(questionMapper.getPublishedSummaryList())
        .thenReturn(List.of(summary("FI-FW-02", KnowledgeArea.ENVIRONMENT, 25),
            summary("FI-FW-02", KnowledgeArea.DAILY_CARE, 25), summary("FI-FW-02", KnowledgeArea.LONG_ABSENCE, 25),
            summary("FI-FW-02", KnowledgeArea.RESPONSIBILITY, 25), summary("FI-SW-01", null, 0)));

    when(examService.getPreparationIssue("FI-FW-02")).thenReturn("");
    when(examService.getPreparationIssue("FI-SW-01")).thenReturn("생활환경 분야의 발행 문제가 부족합니다.");

    List<QuestionCoverage> list = service.getCoverageList();

    assertThat(list).extracting(QuestionCoverage::getProductId).containsExactly("FI-FW-02", "FI-SW-01");
    assertThat(list.get(0).getTotalPoints()).isEqualTo(100);
    assertThat(list.get(0).isReady()).isTrue();
    assertThat(list.get(1).isReady()).isFalse();
    assertThat(list.get(1).getPreparationIssue()).isEqualTo("생활환경 분야의 발행 문제가 부족합니다.");
  }

  private static QuestionSummary summary(String productId, KnowledgeArea area, int points) {
    QuestionSummary summary = new QuestionSummary();
    summary.setProductId(productId);
    summary.setArea(area);
    summary.setQuestionCount(area == null ? 0 : 2);
    summary.setTotalPoints(points);
    return summary;
  }

  private static Question question(QuestionStatus status) {
    Question question = new Question();
    question.setQuestionId(status == null ? null : 9L);
    question.setProductId("FI-FW-02");
    question.setKnowledgeId(1L);
    question.setStatus(status);
    return question;
  }

  private static Knowledge knowledge() {
    Knowledge knowledge = new Knowledge();
    knowledge.setKnowledgeId(1L);
    knowledge.setProductId("FI-FW-02");
    knowledge.setArea(KnowledgeArea.DAILY_CARE);
    return knowledge;
  }

}
