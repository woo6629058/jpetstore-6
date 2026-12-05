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
import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionStatus;
import org.mybatis.jpetstore.domain.QuestionSummary;
import org.mybatis.jpetstore.domain.QuestionType;
import org.mybatis.jpetstore.domain.SourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = MapperTestContext.class)
@Transactional
class QuestionMapperTest {

  @Autowired
  private QuestionMapper mapper;

  @Test
  void getQuestion() {
    Question question = mapper.getQuestion(1);

    assertThat(question.getType()).isEqualTo(QuestionType.MULTIPLE_CHOICE);
    assertThat(question.getOptions()).hasSize(4);
    assertThat(question.getAnswer()).containsExactly("3");
    assertThat(question.getStatus()).isEqualTo(QuestionStatus.PUBLISHED);
    assertThat(question.getPublishedAt()).isNotNull();
  }

  @Test
  void getPublishedQuestionListByProduct() {
    List<Question> list = mapper.getPublishedQuestionListByProduct("FI-FW-02");

    assertThat(list).hasSize(8);
    assertThat(list.stream().mapToInt(Question::getPoints).sum()).isEqualTo(100);
  }

  @Test
  void getQuestionList() {
    assertThat(mapper.getQuestionList("FI-FW-02", null, null, QuestionStatus.DRAFT)).extracting(Question::getQuestionId)
        .containsExactly(1002L, 1001L, 9L);
    assertThat(mapper.getQuestionList(null, null, null, null)).hasSize(42);
    assertThat(mapper.getQuestionList("FI-FW-02", KnowledgeArea.ENVIRONMENT, QuestionType.OX, null))
        .extracting(Question::getQuestionId).containsExactly(9L);
  }

  @Test
  void getPublishedSummaryList() {
    List<QuestionSummary> list = mapper.getPublishedSummaryList();

    assertThat(list).filteredOn(s -> "FI-FW-02".equals(s.getProductId())).hasSize(4)
        .allSatisfy(s -> assertThat(s.getTotalPoints()).isEqualTo(25));
    assertThat(list).filteredOn(s -> "FI-SW-01".equals(s.getProductId())).singleElement()
        .satisfies(s -> assertThat(s.getArea()).isNull());
  }

  @Test
  void insertAndUpdateDraftQuestion() {
    Question question = new Question();
    question.setProductId("FI-FW-02");
    question.setKnowledgeId(2L);
    question.setArea(KnowledgeArea.DAILY_CARE);
    question.setType(QuestionType.SHORT_ANSWER);
    question.setDifficulty(Difficulty.EASY);
    question.setPoints(10);
    question.setQuestion("수돗물을 수조에 넣기 전에 제거해야 하는 성분은?");
    question.setAnswer(List.of("염소", "잔류 염소"));
    question.setStatus(QuestionStatus.DRAFT);
    question.setSourceType(SourceType.AI);
    question.setCreatedAt(new Date());

    mapper.insertQuestion(question);
    question.setPoints(15);
    int updated = mapper.updateQuestion(question);

    assertThat(updated).isEqualTo(1);
    Question saved = mapper.getQuestion(question.getQuestionId());
    assertThat(saved.getPoints()).isEqualTo(15);
    assertThat(saved.getAnswer()).containsExactly("염소", "잔류 염소");
    assertThat(saved.getOptions()).isNull();
  }

  @Test
  void publishedQuestionCannotBeUpdated() {
    Question question = mapper.getQuestion(1);
    question.setPoints(5);

    assertThat(mapper.updateQuestion(question)).isZero();
  }

  @Test
  void updateQuestionStatus() {
    Question question = mapper.getQuestion(9);
    question.setStatus(QuestionStatus.REJECTED);
    question.setReviewedBy("j2ee");
    question.setReviewedAt(new Date());
    question.setRejectReason("정답이 모호함");

    mapper.updateQuestionStatus(question);

    Question saved = mapper.getQuestion(9);
    assertThat(saved.getStatus()).isEqualTo(QuestionStatus.REJECTED);
    assertThat(saved.getRejectReason()).isEqualTo("정답이 모호함");
  }

}
