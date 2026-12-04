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
import org.mybatis.jpetstore.domain.ExamQuestion;
import org.mybatis.jpetstore.domain.QuestionUsage;

/**
 * Mapper for pet_exam_question (question snapshot of an exam).
 */
public interface ExamQuestionMapper {

  ExamQuestion getExamQuestion(long examQuestionId);

  /** Questions of an exam in order (seq). */
  List<ExamQuestion> getExamQuestionListByExam(long examId);

  void insertExamQuestion(ExamQuestion examQuestion);

  /** Bank questions given to a member for a product, with the latest time each was given. */
  List<QuestionUsage> getQuestionUsageList(@Param("userId") String userId, @Param("productId") String productId);

  /** Removes records of an owned, locked exam during an explicit Goldfish reset. */
  int deleteExamQuestionsByExam(long examId);

}
