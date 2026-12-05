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
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionStatus;
import org.mybatis.jpetstore.domain.QuestionSummary;
import org.mybatis.jpetstore.domain.QuestionType;
import org.mybatis.jpetstore.domain.SourceType;
import org.mybatis.jpetstore.mapper.KnowledgeMapper;
import org.mybatis.jpetstore.mapper.QuestionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Question bank review by admins (FR-14): search, manual draft, edit, publish, reject, retire and copy.
 * <p>
 * Status flow: DRAFT → PUBLISHED or REJECTED, PUBLISHED → RETIRED. A PUBLISHED question cannot be edited; retire it and
 * make a DRAFT copy instead.
 */
@Service
public class QuestionReviewService {

  private final QuestionMapper questionMapper;
  private final KnowledgeMapper knowledgeMapper;
  private final QuestionValidator questionValidator;
  private final ExamService examService;

  public QuestionReviewService(QuestionMapper questionMapper, KnowledgeMapper knowledgeMapper,
      QuestionValidator questionValidator, ExamService examService) {
    this.questionMapper = questionMapper;
    this.knowledgeMapper = knowledgeMapper;
    this.questionValidator = questionValidator;
    this.examService = examService;
  }

  public List<Question> searchQuestions(String productId, KnowledgeArea area, QuestionType type,
      QuestionStatus status) {
    return questionMapper.getQuestionList(productId, area, type, status);
  }

  public Question getQuestion(long questionId) {
    return questionMapper.getQuestion(questionId);
  }

  /**
   * Verified knowledge of a product, used as the basis of questions.
   *
   * @param productId
   *          the product id
   *
   * @return the knowledge list
   */
  public List<Knowledge> getKnowledgeList(String productId) {
    if (productId == null || productId.isBlank()) {
      return List.of();
    }
    return knowledgeMapper.getVerifiedKnowledgeListByProduct(productId);
  }

  /**
   * Published questions of every product.
   *
   * @return coverage of each product in product id order
   */
  public List<QuestionCoverage> getCoverageList() {
    Map<String, QuestionCoverage> coverages = new LinkedHashMap<>();
    for (QuestionSummary summary : questionMapper.getPublishedSummaryList()) {
      coverages.computeIfAbsent(summary.getProductId(), id -> new QuestionCoverage(id, summary.getProductName()))
          .add(summary.getArea(), summary.getQuestionCount(), summary.getTotalPoints());
    }
    for (QuestionCoverage coverage : coverages.values()) {
      coverage.setPreparationIssue(examService.getPreparationIssue(coverage.getProductId()));
    }
    return new ArrayList<>(coverages.values());
  }

  /**
   * Registers a question written by an admin as DRAFT.
   *
   * @param question
   *          the question
   *
   * @return the result with the new question id
   */
  @Transactional
  public ReviewResult createQuestion(Question question) {
    question.setQuestionId(null);
    question.setStatus(QuestionStatus.DRAFT);
    question.setSourceType(SourceType.MANUAL);
    question.setCreatedAt(new Date());
    List<String> errors = validate(question);
    if (!errors.isEmpty()) {
      return ReviewResult.failure(errors);
    }
    questionMapper.insertQuestion(question);
    return ReviewResult.success(question.getQuestionId());
  }

  /**
   * Edits a DRAFT question.
   *
   * @param questionId
   *          the question id
   * @param changes
   *          new content (knowledge, type, difficulty, points, question, options, answer, key concepts, explanation)
   *
   * @return the result
   */
  @Transactional
  public ReviewResult updateDraft(long questionId, Question changes) {
    Question question = questionMapper.getQuestion(questionId);
    if (question == null) {
      return ReviewResult.failure("문제를 찾을 수 없습니다.");
    }
    if (question.getStatus() != QuestionStatus.DRAFT) {
      return ReviewResult.failure("검수 대기 상태의 문제만 수정할 수 있습니다. 발행된 문제는 회수한 뒤 복사본을 수정해 주세요.");
    }
    question.setKnowledgeId(changes.getKnowledgeId());
    question.setType(changes.getType());
    question.setDifficulty(changes.getDifficulty());
    question.setPoints(changes.getPoints());
    question.setQuestion(changes.getQuestion());
    question.setOptions(changes.getOptions());
    question.setAnswer(changes.getAnswer());
    question.setKeyConcepts(changes.getKeyConcepts());
    question.setExplanation(changes.getExplanation());
    List<String> errors = validate(question);
    if (!errors.isEmpty()) {
      return ReviewResult.failure(errors);
    }
    if (questionMapper.updateQuestion(question) == 0) {
      return ReviewResult.failure("다른 관리자가 먼저 처리한 문제입니다. 다시 확인해 주세요.");
    }
    return ReviewResult.success(questionId);
  }

  /**
   * Publishes a DRAFT question after validating it again.
   *
   * @param questionId
   *          the question id
   * @param adminId
   *          the admin user id
   *
   * @return the result
   */
  @Transactional
  public ReviewResult publish(long questionId, String adminId) {
    Question question = questionMapper.getQuestion(questionId);
    ReviewResult invalid = checkStatus(question, QuestionStatus.DRAFT, "검수 대기 상태의 문제만 발행할 수 있습니다.");
    if (invalid != null) {
      return invalid;
    }
    List<String> errors = validate(question);
    if (!errors.isEmpty()) {
      return ReviewResult.failure(errors);
    }
    Date now = new Date();
    question.setStatus(QuestionStatus.PUBLISHED);
    question.setReviewedBy(adminId);
    question.setReviewedAt(now);
    question.setPublishedAt(now);
    question.setRejectReason(null);
    questionMapper.updateQuestionStatus(question);
    return ReviewResult.success(questionId);
  }

  /**
   * Rejects a DRAFT question.
   *
   * @param questionId
   *          the question id
   * @param adminId
   *          the admin user id
   * @param reason
   *          the reject reason (required)
   *
   * @return the result
   */
  @Transactional
  public ReviewResult reject(long questionId, String adminId, String reason) {
    if (reason == null || reason.isBlank()) {
      return ReviewResult.failure("반려 사유를 입력해 주세요.");
    }
    Question question = questionMapper.getQuestion(questionId);
    ReviewResult invalid = checkStatus(question, QuestionStatus.DRAFT, "검수 대기 상태의 문제만 반려할 수 있습니다.");
    if (invalid != null) {
      return invalid;
    }
    question.setStatus(QuestionStatus.REJECTED);
    question.setReviewedBy(adminId);
    question.setReviewedAt(new Date());
    question.setRejectReason(reason.trim());
    questionMapper.updateQuestionStatus(question);
    return ReviewResult.success(questionId);
  }

  /**
   * Retires a PUBLISHED question. Retired questions are not given in later exams.
   *
   * @param questionId
   *          the question id
   * @param adminId
   *          the admin user id
   *
   * @return the result
   */
  @Transactional
  public ReviewResult retire(long questionId, String adminId) {
    Question question = questionMapper.getQuestion(questionId);
    ReviewResult invalid = checkStatus(question, QuestionStatus.PUBLISHED, "발행된 문제만 회수할 수 있습니다.");
    if (invalid != null) {
      return invalid;
    }
    question.setStatus(QuestionStatus.RETIRED);
    question.setReviewedBy(adminId);
    question.setReviewedAt(new Date());
    questionMapper.updateQuestionStatus(question);
    return ReviewResult.success(questionId);
  }

  /**
   * Makes a DRAFT copy of a RETIRED or REJECTED question so that it can be edited and reviewed again.
   *
   * @param questionId
   *          the question id
   *
   * @return the result with the id of the copy
   */
  @Transactional
  public ReviewResult copyAsDraft(long questionId) {
    Question question = questionMapper.getQuestion(questionId);
    if (question == null) {
      return ReviewResult.failure("문제를 찾을 수 없습니다.");
    }
    if (question.getStatus() != QuestionStatus.RETIRED && question.getStatus() != QuestionStatus.REJECTED) {
      return ReviewResult.failure("회수 또는 반려된 문제만 복사할 수 있습니다.");
    }
    question.setQuestionId(null);
    question.setStatus(QuestionStatus.DRAFT);
    question.setCreatedAt(new Date());
    question.setReviewedBy(null);
    question.setReviewedAt(null);
    question.setPublishedAt(null);
    question.setRejectReason(null);
    questionMapper.insertQuestion(question);
    return ReviewResult.success(question.getQuestionId());
  }

  private List<String> validate(Question question) {
    Knowledge knowledge = question.getKnowledgeId() == null ? null
        : knowledgeMapper.getKnowledge(question.getKnowledgeId());
    if (knowledge != null) {
      question.setArea(knowledge.getArea());
    }
    List<Question> others = question.getProductId() == null ? List.of()
        : questionMapper.getQuestionList(question.getProductId(), null, null, null);
    return questionValidator.validate(question, knowledge, others);
  }

  private static ReviewResult checkStatus(Question question, QuestionStatus expected, String message) {
    if (question == null) {
      return ReviewResult.failure("문제를 찾을 수 없습니다.");
    }
    return question.getStatus() == expected ? null : ReviewResult.failure(message);
  }

}
