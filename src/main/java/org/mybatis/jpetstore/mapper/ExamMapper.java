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
import org.mybatis.jpetstore.domain.Exam;

/**
 * Mapper for pet_exam.
 */
public interface ExamMapper {

  Exam getExam(long examId);

  /** Locks the member row while creating an exam or recording study completion. */
  String lockUser(String userId);

  /** Locks the exam row to serialize submissions and grading retries. */
  Exam getExamForUpdate(long examId);

  /** Exams of a member, newest first. */
  List<Exam> getExamListByUser(String userId);

  /** Exams of a member for a product, newest first. */
  List<Exam> getExamListByUserAndProduct(@Param("userId") String userId, @Param("productId") String productId);

  void insertExam(Exam exam);

  /** Updates status, score, result, submit time and retry time. */
  int updateExam(Exam exam);

  /** Removes records of an owned, locked exam during an explicit Goldfish reset. */
  int deleteExam(long examId);

}
