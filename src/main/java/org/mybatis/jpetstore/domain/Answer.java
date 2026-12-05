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
 * Answer and grading result of an exam question (pet_answer).
 */
public class Answer implements Serializable {

  private static final long serialVersionUID = 1L;

  private Long examQuestionId;
  private String userAnswer;
  private Boolean correct;
  private Integer score;
  private List<String> includedConcepts;
  private List<String> missingConcepts;
  private String feedback;
  private boolean offTopic;

  public Long getExamQuestionId() {
    return examQuestionId;
  }

  public void setExamQuestionId(Long examQuestionId) {
    this.examQuestionId = examQuestionId;
  }

  public String getUserAnswer() {
    return userAnswer;
  }

  public void setUserAnswer(String userAnswer) {
    this.userAnswer = userAnswer;
  }

  public Boolean getCorrect() {
    return correct;
  }

  public void setCorrect(Boolean correct) {
    this.correct = correct;
  }

  public Integer getScore() {
    return score;
  }

  public void setScore(Integer score) {
    this.score = score;
  }

  public List<String> getIncludedConcepts() {
    return includedConcepts;
  }

  public void setIncludedConcepts(List<String> includedConcepts) {
    this.includedConcepts = includedConcepts;
  }

  public List<String> getMissingConcepts() {
    return missingConcepts;
  }

  public void setMissingConcepts(List<String> missingConcepts) {
    this.missingConcepts = missingConcepts;
  }

  public String getFeedback() {
    return feedback;
  }

  public void setFeedback(String feedback) {
    this.feedback = feedback;
  }

  public boolean isOffTopic() {
    return offTopic;
  }

  public void setOffTopic(boolean offTopic) {
    this.offTopic = offTopic;
  }

}
