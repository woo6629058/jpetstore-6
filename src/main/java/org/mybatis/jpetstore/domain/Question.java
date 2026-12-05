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
import java.util.Date;
import java.util.List;

/**
 * Question in the question bank (pet_question). Options, answer and key concepts are stored as text separated by "|".
 * <p>
 * answer: the option number (1-4) for MULTIPLE_CHOICE, "O" or "X" for OX, accepted answers for SHORT_ANSWER, and the
 * reference answer for ESSAY.
 */
public class Question implements Serializable {

  private static final long serialVersionUID = 1L;

  private Long questionId;
  private String productId;
  private Long knowledgeId;
  private KnowledgeArea area;
  private QuestionType type;
  private Difficulty difficulty;
  private int points;
  private String question;
  private List<String> options;
  private List<String> answer;
  private List<String> keyConcepts;
  private String explanation;
  private QuestionStatus status;
  private SourceType sourceType;
  private Date createdAt;
  private String reviewedBy;
  private Date reviewedAt;
  private Date publishedAt;
  private String rejectReason;

  public Long getQuestionId() {
    return questionId;
  }

  public void setQuestionId(Long questionId) {
    this.questionId = questionId;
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

  public QuestionStatus getStatus() {
    return status;
  }

  public void setStatus(QuestionStatus status) {
    this.status = status;
  }

  public SourceType getSourceType() {
    return sourceType;
  }

  public void setSourceType(SourceType sourceType) {
    this.sourceType = sourceType;
  }

  public Date getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Date createdAt) {
    this.createdAt = createdAt;
  }

  public String getReviewedBy() {
    return reviewedBy;
  }

  public void setReviewedBy(String reviewedBy) {
    this.reviewedBy = reviewedBy;
  }

  public Date getReviewedAt() {
    return reviewedAt;
  }

  public void setReviewedAt(Date reviewedAt) {
    this.reviewedAt = reviewedAt;
  }

  public Date getPublishedAt() {
    return publishedAt;
  }

  public void setPublishedAt(Date publishedAt) {
    this.publishedAt = publishedAt;
  }

  public String getRejectReason() {
    return rejectReason;
  }

  public void setRejectReason(String rejectReason) {
    this.rejectReason = rejectReason;
  }

}
