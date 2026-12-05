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
package org.mybatis.jpetstore.domain;

import java.io.Serializable;
import java.util.List;

/**
 * Snapshot of a question given in an exam (pet_exam_question). questionId points to the original question.
 */
public class ExamQuestion implements Serializable {

  private static final long serialVersionUID = 1L;

  private Long examQuestionId;
  private Long examId;
  private Long questionId;
  private int seq;
  private Long knowledgeId;
  private KnowledgeArea area;
  private QuestionType type;
  private String question;
  private List<String> options;
  private List<String> answer;
  private List<String> keyConcepts;
  private String explanation;
  private Difficulty difficulty;
  private int points;

  public Long getExamQuestionId() {
    return examQuestionId;
  }

  public void setExamQuestionId(Long examQuestionId) {
    this.examQuestionId = examQuestionId;
  }

  public Long getExamId() {
    return examId;
  }

  public void setExamId(Long examId) {
    this.examId = examId;
  }

  public Long getQuestionId() {
    return questionId;
  }

  public void setQuestionId(Long questionId) {
    this.questionId = questionId;
  }

  public int getSeq() {
    return seq;
  }

  public void setSeq(int seq) {
    this.seq = seq;
  }

  public Long getKnowledgeId() {
    return knowledgeId;
  }

  public void setKnowledgeId(Long knowledgeId) {
    this.knowledgeId = knowledgeId;
  }

  public KnowledgeArea getArea() {
    return area;
  }

  public void setArea(KnowledgeArea area) {
    this.area = area;
  }

  public QuestionType getType() {
    return type;
  }

  public void setType(QuestionType type) {
    this.type = type;
  }

  public String getQuestion() {
    return question;
  }

  public void setQuestion(String question) {
    this.question = question;
  }

  public List<String> getOptions() {
    return options;
  }

  public void setOptions(List<String> options) {
    this.options = options;
  }

  public List<String> getAnswer() {
    return answer;
  }

  public void setAnswer(List<String> answer) {
    this.answer = answer;
  }

  public List<String> getKeyConcepts() {
    return keyConcepts;
  }

  public void setKeyConcepts(List<String> keyConcepts) {
    this.keyConcepts = keyConcepts;
  }

  public String getExplanation() {
    return explanation;
  }

  public void setExplanation(String explanation) {
    this.explanation = explanation;
  }

  public Difficulty getDifficulty() {
    return difficulty;
  }

  public void setDifficulty(Difficulty difficulty) {
    this.difficulty = difficulty;
  }

  public int getPoints() {
    return points;
  }

  public void setPoints(int points) {
    this.points = points;
  }

}
