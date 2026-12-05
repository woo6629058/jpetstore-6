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

import java.util.ArrayList;
import java.util.List;

import org.mybatis.jpetstore.domain.Question;

/**
 * Result of AI question draft generation: questions saved as DRAFT, questions rejected by validation, and an error when
 * the AI call itself failed.
 */
public class GenerationResult {

  private final List<Question> savedQuestions = new ArrayList<>();
  private final List<RejectedDraft> rejectedDrafts = new ArrayList<>();
  private String error;

  public static GenerationResult failure(String error) {
    GenerationResult result = new GenerationResult();
    result.error = error;
    return result;
  }

  public void addSaved(Question question) {
    savedQuestions.add(question);
  }

  public void addRejected(Question question, List<String> errors) {
    rejectedDrafts.add(new RejectedDraft(question, errors));
  }

  public List<Question> getSavedQuestions() {
    return savedQuestions;
  }

  public List<RejectedDraft> getRejectedDrafts() {
    return rejectedDrafts;
  }

  public String getError() {
    return error;
  }

  public boolean isFailed() {
    return error != null;
  }

  /**
   * A generated question that failed validation and was not saved.
   */
  public static class RejectedDraft {

    private final Question question;
    private final List<String> errors;

    public RejectedDraft(Question question, List<String> errors) {
      this.question = question;
      this.errors = List.copyOf(errors);
    }

    public Question getQuestion() {
      return question;
    }

    public List<String> getErrors() {
      return errors;
    }

  }

}
