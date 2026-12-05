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

/**
 * Status of an exam (시험 상태).
 */
public enum ExamStatus {

  READY("응시 중"), SUBMITTED("제출"), GRADING_PENDING("채점 대기"), DONE("채점 완료");

  private final String label;

  ExamStatus(String label) {
    this.label = label;
  }

  /**
   * Gets the Korean label for screens.
   *
   * @return the label
   */
  public String getLabel() {
    return label;
  }

}
