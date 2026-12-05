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
package org.mybatis.jpetstore.service.ai;

import java.util.List;

/**
 * Result of essay grading. The caller must check that the score is between 0 and the max score.
 */
public class EssayGradingResult {

  private List<String> includedConcepts;
  private List<String> missingConcepts;
  private int score;
  private String feedback;
  private boolean offTopic;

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

  public int getScore() {
    return score;
  }

  public void setScore(int score) {
    this.score = score;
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
