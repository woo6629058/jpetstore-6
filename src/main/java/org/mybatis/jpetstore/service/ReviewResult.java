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

import java.util.List;

/**
 * Result of a question bank action. On success, questionId is the saved (or newly created) question.
 */
public class ReviewResult {

  private final Long questionId;
  private final List<String> errors;

  private ReviewResult(Long questionId, List<String> errors) {
    this.questionId = questionId;
    this.errors = errors;
  }

  public static ReviewResult success(Long questionId) {
    return new ReviewResult(questionId, List.of());
  }

  public static ReviewResult failure(List<String> errors) {
    return new ReviewResult(null, List.copyOf(errors));
  }

  public static ReviewResult failure(String error) {
    return new ReviewResult(null, List.of(error));
  }

  public boolean isSuccess() {
    return errors.isEmpty();
  }

  public Long getQuestionId() {
    return questionId;
  }

  public List<String> getErrors() {
    return errors;
  }

}
