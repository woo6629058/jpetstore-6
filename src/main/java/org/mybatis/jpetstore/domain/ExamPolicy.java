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

/**
 * Exam policy of a product (pet_exam_policy). areaWeights is stored like "ENVIRONMENT:25|DAILY_CARE:25|...".
 */
public class ExamPolicy implements Serializable {

  private static final long serialVersionUID = 1L;

  private String productId;
  private RiskLevel riskLevel;
  private int passScore;
  private String areaWeights;

  public String getProductId() {
    return productId;
  }

  public void setProductId(String productId) {
    this.productId = productId;
  }

  public RiskLevel getRiskLevel() {
    return riskLevel;
  }

  public void setRiskLevel(RiskLevel riskLevel) {
    this.riskLevel = riskLevel;
  }

  public int getPassScore() {
    return passScore;
  }

  public void setPassScore(int passScore) {
    this.passScore = passScore;
  }

  public String getAreaWeights() {
    return areaWeights;
  }

  public void setAreaWeights(String areaWeights) {
    this.areaWeights = areaWeights;
  }

}
