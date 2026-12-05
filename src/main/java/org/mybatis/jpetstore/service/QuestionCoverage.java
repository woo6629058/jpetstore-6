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

import java.util.EnumMap;
import java.util.Map;

import org.mybatis.jpetstore.domain.KnowledgeArea;

/**
 * Published questions of a product, shown on the admin question bank screen.
 * <p>
 * Whether an exam can start is decided by the real exam rules ({@link ExamService#getPreparationIssue(String)}).
 */
public class QuestionCoverage {

  private final String productId;
  private final String productName;
  private final Map<KnowledgeArea, Integer> areaPoints = new EnumMap<>(KnowledgeArea.class);
  private int questionCount;
  private String preparationIssue;

  public QuestionCoverage(String productId, String productName) {
    this.productId = productId;
    this.productName = productName;
    for (KnowledgeArea area : KnowledgeArea.values()) {
      areaPoints.put(area, 0);
    }
  }

  /**
   * Adds published questions of an area.
   *
   * @param area
   *          the area
   * @param count
   *          the number of questions
   * @param points
   *          the total points
   */
  public void add(KnowledgeArea area, int count, int points) {
    if (area == null) {
      return;
    }
    areaPoints.merge(area, points, Integer::sum);
    questionCount += count;
  }

  public String getProductId() {
    return productId;
  }

  public String getProductName() {
    return productName;
  }

  public Map<KnowledgeArea, Integer> getAreaPoints() {
    return areaPoints;
  }

  public int getQuestionCount() {
    return questionCount;
  }

  public int getTotalPoints() {
    return areaPoints.values().stream().mapToInt(Integer::intValue).sum();
  }

  /** Empty if an exam can start, otherwise the reason (ex. "발행 문제가 부족합니다.\n책임구매: 3개 · 서술형 1개, 생활환경: 1개"). */
  public String getPreparationIssue() {
    return preparationIssue;
  }

  public void setPreparationIssue(String preparationIssue) {
    this.preparationIssue = preparationIssue;
  }

  public boolean isReady() {
    return preparationIssue != null && preparationIssue.isEmpty();
  }

}
