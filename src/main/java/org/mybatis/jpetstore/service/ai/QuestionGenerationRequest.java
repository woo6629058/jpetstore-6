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

import org.mybatis.jpetstore.domain.Category;
import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.domain.QuestionType;

/**
 * Request to generate question drafts. Only the knowledge and existing JPetStore data (PRODUCT, CATEGORY, ITEM) are
 * sent to the AI.
 */
public class QuestionGenerationRequest {

  private Product product;
  private Category category;
  private List<Item> items;
  private Knowledge knowledge;
  private QuestionType type;
  private Difficulty difficulty;
  private int points;
  private int count;
  private List<String> existingQuestions;

  public Product getProduct() {
    return product;
  }

  public void setProduct(Product product) {
    this.product = product;
  }

  public Category getCategory() {
    return category;
  }

  public void setCategory(Category category) {
    this.category = category;
  }

  public List<Item> getItems() {
    return items;
  }

  public void setItems(List<Item> items) {
    this.items = items;
  }

  public Knowledge getKnowledge() {
    return knowledge;
  }

  public void setKnowledge(Knowledge knowledge) {
    this.knowledge = knowledge;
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

  public int getCount() {
    return count;
  }

  public void setCount(int count) {
    this.count = count;
  }

  /** Questions already in the bank for the same knowledge, so the AI does not ask the same thing again. */
  public List<String> getExistingQuestions() {
    return existingQuestions;
  }

  public void setExistingQuestions(List<String> existingQuestions) {
    this.existingQuestions = existingQuestions;
  }

}
