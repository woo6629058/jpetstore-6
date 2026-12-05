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
package org.mybatis.jpetstore.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionStatus;
import org.mybatis.jpetstore.domain.QuestionSummary;
import org.mybatis.jpetstore.domain.QuestionType;

/**
 * Mapper for pet_question (question bank).
 */
public interface QuestionMapper {

  Question getQuestion(long questionId);

  /** Search for the admin screen. Null conditions are ignored. */
  List<Question> getQuestionList(@Param("productId") String productId, @Param("area") KnowledgeArea area,
      @Param("type") QuestionType type, @Param("status") QuestionStatus status);

  /** Number and points of PUBLISHED questions by product and area. Every product is included. */
  List<QuestionSummary> getPublishedSummaryList();

  /** Questions that can be given in an exam. */
  List<Question> getPublishedQuestionListByProduct(String productId);

  void insertQuestion(Question question);

  /** Updates the content of a DRAFT question. Returns 0 if the question is not DRAFT. */
  int updateQuestion(Question question);

  /** Updates status, reviewer, review/publish time and reject reason. */
  int updateQuestionStatus(Question question);

}
