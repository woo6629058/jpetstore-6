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

/**
 * Exam taken by a member (pet_exam).
 */
public class Exam implements Serializable {

  private static final long serialVersionUID = 1L;

  private Long examId;
  private String userId;
  private String productId;
  private ExamStatus status;
  private Integer totalScore;
  private int passScore;
  private ExamResult result;
  private Date startedAt;
  private Date submittedAt;
  private Date retryAvailableAt;

  public Long getExamId() {
    return examId;
  }

  public void setExamId(Long examId) {
    this.examId = examId;
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }

  public String getProductId() {
    return productId;
  }

  public void setProductId(String productId) {
    this.productId = productId;
  }

  public ExamStatus getStatus() {
    return status;
  }

  public void setStatus(ExamStatus status) {
    this.status = status;
  }

  public Integer getTotalScore() {
    return totalScore;
  }

  public void setTotalScore(Integer totalScore) {
    this.totalScore = totalScore;
  }

  public int getPassScore() {
    return passScore;
  }

  public void setPassScore(int passScore) {
    this.passScore = passScore;
  }

  public ExamResult getResult() {
    return result;
  }

  public void setResult(ExamResult result) {
    this.result = result;
  }

  public Date getStartedAt() {
    return startedAt;
  }

  public void setStartedAt(Date startedAt) {
    this.startedAt = startedAt;
  }

  public Date getSubmittedAt() {
    return submittedAt;
  }

  public void setSubmittedAt(Date submittedAt) {
    this.submittedAt = submittedAt;
  }

  public Date getRetryAvailableAt() {
    return retryAvailableAt;
  }

  public void setRetryAvailableAt(Date retryAvailableAt) {
    this.retryAvailableAt = retryAvailableAt;
  }

}
