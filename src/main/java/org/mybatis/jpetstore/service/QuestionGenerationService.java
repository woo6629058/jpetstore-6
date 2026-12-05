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
import java.util.List;
import java.util.stream.Collectors;

import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionStatus;
import org.mybatis.jpetstore.domain.QuestionType;
import org.mybatis.jpetstore.domain.SourceType;
import org.mybatis.jpetstore.mapper.CategoryMapper;
import org.mybatis.jpetstore.mapper.ItemMapper;
import org.mybatis.jpetstore.mapper.KnowledgeMapper;
import org.mybatis.jpetstore.mapper.ProductMapper;
import org.mybatis.jpetstore.mapper.QuestionMapper;
import org.mybatis.jpetstore.service.ai.AiClient;
import org.mybatis.jpetstore.service.ai.QuestionGenerationRequest;
import org.springframework.stereotype.Service;

/**
 * AI question draft generation by admins (FR-04).
 * <p>
 * Only the verified knowledge and the existing JPetStore data (PRODUCT, CATEGORY, ITEM) are sent to the AI. Each
 * generated question is checked by the server (request conditions + {@link QuestionValidator}) and only valid ones are
 * saved as DRAFT with source type AI. Admins then review and publish them.
 * <p>
 * Not transactional on purpose: the AI call can take long, so it must not hold a DB connection. Each valid question is
 * saved on its own.
 */
@Service
public class QuestionGenerationService {

  /** Maximum number of questions in one request. */
  public static final int MAX_COUNT = 10;

  private final AiClient aiClient;
  private final QuestionValidator questionValidator;
  private final QuestionMapper questionMapper;
  private final KnowledgeMapper knowledgeMapper;
  private final ProductMapper productMapper;
  private final CategoryMapper categoryMapper;
  private final ItemMapper itemMapper;

  public QuestionGenerationService(AiClient aiClient, QuestionValidator questionValidator,
      QuestionMapper questionMapper, KnowledgeMapper knowledgeMapper, ProductMapper productMapper,
      CategoryMapper categoryMapper, ItemMapper itemMapper) {
    this.aiClient = aiClient;
    this.questionValidator = questionValidator;
    this.questionMapper = questionMapper;
    this.knowledgeMapper = knowledgeMapper;
    this.productMapper = productMapper;
    this.categoryMapper = categoryMapper;
    this.itemMapper = itemMapper;
  }

  /**
   * Generates question drafts and saves the valid ones as DRAFT.
   *
   * @param productId
   *          the product id
   * @param knowledgeId
   *          the knowledge used as the basis
   * @param type
   *          the question type
   * @param difficulty
   *          the difficulty
   * @param points
   *          the points of each question
   * @param count
   *          the number of questions (1 - MAX_COUNT)
   *
   * @return saved and rejected questions
   */
  public GenerationResult generate(String productId, Long knowledgeId, QuestionType type, Difficulty difficulty,
      int points, int count) {
    String requestError = checkRequest(type, difficulty, points, count);
    if (requestError != null) {
      return GenerationResult.failure(requestError);
    }
    Product product = productId == null ? null : productMapper.getProduct(productId);
    if (product == null) {
      return GenerationResult.failure("상품을 찾을 수 없습니다.");
    }
    Knowledge knowledge = knowledgeId == null ? null : knowledgeMapper.getKnowledge(knowledgeId);
    if (knowledge == null || !productId.equals(knowledge.getProductId()) || !knowledge.isVerified()) {
      return GenerationResult.failure("이 상품의 검증된 지식을 선택해 주세요.");
    }

    QuestionGenerationRequest request = new QuestionGenerationRequest();
    request.setProduct(product);
    request.setCategory(categoryMapper.getCategory(product.getCategoryId()));
    request.setItems(itemMapper.getItemListByProduct(productId));
    request.setKnowledge(knowledge);
    request.setType(type);
    request.setDifficulty(difficulty);
    request.setPoints(points);
    request.setCount(count);
    request.setExistingQuestions(questionMapper.getQuestionList(productId, null, null, null).stream()
        .filter(q -> knowledgeId.equals(q.getKnowledgeId()) && q.getStatus() != QuestionStatus.REJECTED)
        .map(Question::getQuestion).limit(30).collect(Collectors.toList()));

    List<Question> drafts;
    try {
      drafts = aiClient.generateQuestions(request);
    } catch (RuntimeException e) {
      return GenerationResult.failure("AI 초안 생성에 실패했습니다. 잠시 후 다시 시도해 주세요. (" + e.getMessage() + ")");
    }
    if (drafts == null || drafts.isEmpty()) {
      return GenerationResult.failure("AI가 초안을 만들지 못했습니다. 다시 시도해 주세요.");
    }

    GenerationResult result = new GenerationResult();
    List<Question> existing = new ArrayList<>(questionMapper.getQuestionList(productId, null, null, null));
    for (Question draft : drafts) {
      List<String> errors = checkDraft(draft, request);
      prepare(draft, knowledge);
      errors.addAll(questionValidator.validate(draft, knowledge, existing));
      if (errors.isEmpty()) {
        questionMapper.insertQuestion(draft);
        existing.add(draft);
        result.addSaved(draft);
      } else {
        result.addRejected(draft, errors);
      }
    }
    return result;
  }

  private static String checkRequest(QuestionType type, Difficulty difficulty, int points, int count) {
    if (type == null || difficulty == null) {
      return "문제 유형과 난이도를 선택해 주세요.";
    }
    if (points < 1 || points > 100) {
      return "배점은 1~100점 사이여야 합니다.";
    }
    if (count < 1 || count > MAX_COUNT) {
      return "생성 개수는 1~" + MAX_COUNT + "개 사이여야 합니다.";
    }
    return null;
  }

  /**
   * Checks that the AI followed the request (FR-04: knowledge, type, difficulty and points must match).
   */
  private static List<String> checkDraft(Question draft, QuestionGenerationRequest request) {
    List<String> errors = new ArrayList<>();
    if (draft.getKnowledgeId() != null && !draft.getKnowledgeId().equals(request.getKnowledge().getKnowledgeId())) {
      errors.add("AI가 요청과 다른 근거 지식을 사용했습니다.");
    }
    if (draft.getType() != request.getType()) {
      errors.add("문제 유형이 요청과 다릅니다.");
    }
    if (draft.getDifficulty() != request.getDifficulty()) {
      errors.add("난이도가 요청과 다릅니다.");
    }
    if (draft.getPoints() != request.getPoints()) {
      errors.add("배점이 요청과 다릅니다.");
    }
    return errors;
  }

  /**
   * Fields decided by the server, not by the AI.
   */
  private static void prepare(Question draft, Knowledge knowledge) {
    draft.setQuestionId(null);
    draft.setProductId(knowledge.getProductId());
    draft.setKnowledgeId(knowledge.getKnowledgeId());
    draft.setArea(knowledge.getArea());
    draft.setStatus(QuestionStatus.DRAFT);
    draft.setSourceType(SourceType.AI);
    draft.setCreatedAt(new Date());
    draft.setReviewedBy(null);
    draft.setReviewedAt(null);
    draft.setPublishedAt(null);
    draft.setRejectReason(null);
  }

}
