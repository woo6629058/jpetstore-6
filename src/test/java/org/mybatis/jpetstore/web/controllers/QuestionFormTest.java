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
package org.mybatis.jpetstore.web.controllers;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionType;

class QuestionFormTest {

  @Test
  void multipleChoiceKeepsOptions() {
    QuestionForm form = form(QuestionType.MULTIPLE_CHOICE, " 2 ");
    form.setOption1("a");
    form.setOption2("b");
    form.setOption3("c");
    form.setKeyConcepts("무시됨");

    Question question = form.toQuestion();

    assertThat(question.getOptions()).containsExactly("a", "b", "c", "");
    assertThat(question.getAnswer()).containsExactly("2");
    assertThat(question.getKeyConcepts()).isNull();
  }

  @Test
  void shortAnswerSplitsAcceptedAnswers() {
    Question question = form(QuestionType.SHORT_ANSWER, "물잡이 | 사이클링").toQuestion();

    assertThat(question.getAnswer()).containsExactly("물잡이", "사이클링");
    assertThat(question.getOptions()).isNull();
  }

  @Test
  void oxIsUpperCaseAndEssayKeepsConcepts() {
    assertThat(form(QuestionType.OX, "x").toQuestion().getAnswer()).containsExactly("X");
    QuestionForm essay = form(QuestionType.ESSAY, "기준 답안");
    essay.setKeyConcepts("소량 급여|부분 환수");
    assertThat(essay.toQuestion().getKeyConcepts()).containsExactly("소량 급여", "부분 환수");
  }

  @Test
  void fromQuestion() {
    Question question = new Question();
    question.setType(QuestionType.SHORT_ANSWER);
    question.setAnswer(List.of("물잡이", "사이클링"));

    assertThat(QuestionForm.from(question).getAnswer()).isEqualTo("물잡이|사이클링");
  }

  private static QuestionForm form(QuestionType type, String answer) {
    QuestionForm form = new QuestionForm();
    form.setProductId("FI-FW-02");
    form.setKnowledgeId(1L);
    form.setType(type);
    form.setPoints(10);
    form.setQuestion("문제");
    form.setAnswer(answer);
    return form;
  }

}
