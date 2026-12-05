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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionType;
import org.mybatis.jpetstore.mapper.typehandler.StringListTypeHandler;

/**
 * Form of the admin question screen.
 * <p>
 * Accepted answers (SHORT_ANSWER) and key concepts (ESSAY) are typed in one line separated by "|".
 */
public class QuestionForm {

  private String productId;
  private Long knowledgeId;
  private QuestionType type;
  private Difficulty difficulty;
  private Integer points;
  private String question;
  private String option1;
  private String option2;
  private String option3;
  private String option4;
  private String answer;
  private String keyConcepts;
  private String explanation;

  /**
   * Makes a form from a saved question.
   *
   * @param question
   *          the question
   *
   * @return the form
   */
  public static QuestionForm from(Question question) {
    QuestionForm form = new QuestionForm();
    form.setProductId(question.getProductId());
    form.setKnowledgeId(question.getKnowledgeId());
    form.setType(question.getType());
    form.setDifficulty(question.getDifficulty());
    form.setPoints(question.getPoints());
    form.setQuestion(question.getQuestion());
    List<String> options = question.getOptions() == null ? List.of() : question.getOptions();
    form.setOption1(options.size() > 0 ? options.get(0) : null);
    form.setOption2(options.size() > 1 ? options.get(1) : null);
    form.setOption3(options.size() > 2 ? options.get(2) : null);
    form.setOption4(options.size() > 3 ? options.get(3) : null);
    form.setAnswer(
        question.getAnswer() == null ? null : String.join(StringListTypeHandler.SEPARATOR, question.getAnswer()));
    form.setKeyConcepts(question.getKeyConcepts() == null ? null
        : String.join(StringListTypeHandler.SEPARATOR, question.getKeyConcepts()));
    form.setExplanation(question.getExplanation());
    return form;
  }

  /**
   * Makes a question from the form. Options are kept only for MULTIPLE_CHOICE and key concepts only for ESSAY.
   *
   * @return the question (not saved)
   */
  public Question toQuestion() {
    Question result = new Question();
    result.setProductId(productId);
    result.setKnowledgeId(knowledgeId);
    result.setType(type);
    result.setDifficulty(difficulty);
    result.setPoints(points == null ? 0 : points);
    result.setQuestion(trim(question));
    result.setExplanation(trim(explanation));
    if (type == QuestionType.MULTIPLE_CHOICE) {
      result.setOptions(new ArrayList<>(Arrays.asList(nz(option1), nz(option2), nz(option3), nz(option4))));
    }
    String answerText = nz(answer);
    if (type == QuestionType.SHORT_ANSWER) {
      result.setAnswer(StringListTypeHandler.split(answerText));
    } else if (answerText.isEmpty()) {
      result.setAnswer(new ArrayList<>());
    } else if (type == QuestionType.OX) {
      result.setAnswer(new ArrayList<>(List.of(answerText.toUpperCase(Locale.ROOT))));
    } else {
      result.setAnswer(new ArrayList<>(List.of(answerText)));
    }
    if (type == QuestionType.ESSAY) {
      result.setKeyConcepts(StringListTypeHandler.split(nz(keyConcepts)));
    }
    return result;
  }

  private static String nz(String text) {
    return text == null ? "" : text.trim();
  }

  private static String trim(String text) {
    return text == null ? null : text.trim();
  }

  public String getProductId() {
    return productId;
  }

  public void setProductId(String productId) {
    this.productId = productId;
  }

  public Long getKnowledgeId() {
    return knowledgeId;
  }

  public void setKnowledgeId(Long knowledgeId) {
    this.knowledgeId = knowledgeId;
  }

  public QuestionType getType() {
    return type;
  }

  public void setType(QuestionType type) {
    this.type = type;
  }

  public Difficulty getDifficulty() {
    return difficulty;
  }

  public void setDifficulty(Difficulty difficulty) {
    this.difficulty = difficulty;
  }

  public Integer getPoints() {
    return points;
  }

  public void setPoints(Integer points) {
    this.points = points;
  }

  public String getQuestion() {
    return question;
  }

  public void setQuestion(String question) {
    this.question = question;
  }

  public String getOption1() {
    return option1;
  }

  public void setOption1(String option1) {
    this.option1 = option1;
  }

  public String getOption2() {
    return option2;
  }

  public void setOption2(String option2) {
    this.option2 = option2;
  }

  public String getOption3() {
    return option3;
  }

  public void setOption3(String option3) {
    this.option3 = option3;
  }

  public String getOption4() {
    return option4;
  }

  public void setOption4(String option4) {
    this.option4 = option4;
  }

  public String getAnswer() {
    return answer;
  }

  public void setAnswer(String answer) {
    this.answer = answer;
  }

  public String getKeyConcepts() {
    return keyConcepts;
  }

  public void setKeyConcepts(String keyConcepts) {
    this.keyConcepts = keyConcepts;
  }

  public String getExplanation() {
    return explanation;
  }

  public void setExplanation(String explanation) {
    this.explanation = explanation;
  }

}
