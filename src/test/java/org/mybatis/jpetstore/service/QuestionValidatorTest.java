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

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionStatus;
import org.mybatis.jpetstore.domain.QuestionType;

class QuestionValidatorTest {

  private final QuestionValidator validator = new QuestionValidator();

  @Test
  void validMultipleChoice() {
    assertThat(validator.validate(multipleChoice(), knowledge(), List.of())).isEmpty();
  }

  @Test
  void multipleChoiceNeedsFourOptionsAndAnswerInRange() {
    Question question = multipleChoice();
    question.setOptions(new ArrayList<>(List.of("a", "b", "", "d")));
    question.setAnswer(new ArrayList<>(List.of("5")));

    assertThat(validator.validate(question, knowledge(), List.of())).containsExactly("객관식은 선택지 4개를 모두 입력해야 합니다.",
        "객관식 정답은 1~4 중 하나여야 합니다.");
  }

  @Test
  void multipleChoiceOptionsMustBeDifferent() {
    Question question = multipleChoice();
    question.setOptions(new ArrayList<>(List.of("a", "b", "a", "d")));

    assertThat(validator.validate(question, knowledge(), List.of())).containsExactly("객관식 선택지 4개는 서로 달라야 합니다.");
  }

  @Test
  void knowledgeMustBeVerifiedKnowledgeOfTheProduct() {
    Knowledge other = knowledge();
    other.setProductId("FI-SW-01");
    Knowledge unverified = knowledge();
    unverified.setVerified(false);

    assertThat(validator.validate(multipleChoice(), null, List.of())).containsExactly("근거 지식을 찾을 수 없습니다.");
    assertThat(validator.validate(multipleChoice(), other, List.of())).containsExactly("근거 지식이 이 상품의 지식이 아닙니다.");
    assertThat(validator.validate(multipleChoice(), unverified, List.of()))
        .containsExactly("검증되지 않은 지식은 근거로 사용할 수 없습니다.");
  }

  @Test
  void essayConceptsMustBeInKnowledge() {
    Question question = base(QuestionType.ESSAY);
    question.setAnswer(new ArrayList<>(List.of("여과기가 있는 넓은 수조가 필요하다.")));
    question.setKeyConcepts(new ArrayList<>(List.of("여과기", "산소")));

    assertThat(validator.validate(question, knowledge(), List.of()))
        .containsExactly("필수 개념 '산소'이(가) 근거 지식의 필수 개념에 없습니다.");
  }

  @Test
  void oxAndShortAnswer() {
    Question ox = base(QuestionType.OX);
    ox.setAnswer(new ArrayList<>(List.of("Y")));
    Question shortAnswer = base(QuestionType.SHORT_ANSWER);
    shortAnswer.setAnswer(new ArrayList<>());

    assertThat(validator.validate(ox, knowledge(), List.of())).containsExactly("OX 정답은 O 또는 X여야 합니다.");
    assertThat(validator.validate(shortAnswer, knowledge(), List.of())).containsExactly("단답형은 허용 답안을 1개 이상 입력해 주세요.");
  }

  @Test
  void similarQuestionOfSameProductIsRejected() {
    Question similar = multipleChoice();
    similar.setQuestionId(7L);
    similar.setStatus(QuestionStatus.PUBLISHED);
    Question retired = multipleChoice();
    retired.setQuestionId(8L);
    retired.setStatus(QuestionStatus.RETIRED);

    assertThat(validator.validate(multipleChoice(), knowledge(), List.of(similar, retired)))
        .containsExactly("문제 #7와(과) 단어 일치율이 100%입니다. 70% 미만이어야 합니다.");
  }

  @Test
  void similarityIgnoresPunctuationAndCase() {
    assertThat(QuestionValidator.words("금붕어를 기르기에, 적합한 환경은?")).containsExactlyInAnyOrder("금붕어를", "기르기에", "적합한", "환경은");
    assertThat(QuestionValidator.similarity(QuestionValidator.words("a b c d"), QuestionValidator.words("A b c e")))
        .isEqualTo(0.6);
  }

  private static Question multipleChoice() {
    Question question = base(QuestionType.MULTIPLE_CHOICE);
    question.setOptions(new ArrayList<>(List.of("작은 어항", "여과기가 있는 넓은 수조", "창가의 어항", "뜨거운 수조")));
    question.setAnswer(new ArrayList<>(List.of("2")));
    return question;
  }

  private static Question base(QuestionType type) {
    Question question = new Question();
    question.setProductId("FI-FW-02");
    question.setKnowledgeId(1L);
    question.setType(type);
    question.setDifficulty(Difficulty.EASY);
    question.setPoints(10);
    question.setQuestion("금붕어를 기르기에 가장 적합한 환경은?");
    return question;
  }

  private static Knowledge knowledge() {
    Knowledge knowledge = new Knowledge();
    knowledge.setKnowledgeId(1L);
    knowledge.setProductId("FI-FW-02");
    knowledge.setArea(KnowledgeArea.ENVIRONMENT);
    knowledge.setKeyConcepts(List.of("여과기", "넓은 수조", "물잡이", "수온"));
    knowledge.setVerified(true);
    return knowledge;
  }

}
