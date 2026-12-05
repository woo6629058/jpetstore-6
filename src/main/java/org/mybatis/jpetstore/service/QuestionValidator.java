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
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionStatus;
import org.springframework.stereotype.Component;

/**
 * Format validation of a question before it is saved as DRAFT or published (FR-04, FR-14).
 * <p>
 * Used for AI drafts, manual questions and edited questions. Each error is a message for the admin screen.
 */
@Component
public class QuestionValidator {

  /** Questions of the same product must be less similar than this (Jaccard similarity of words). */
  public static final double MAX_SIMILARITY = 0.7;

  /**
   * Validates a question.
   *
   * @param question
   *          the question to check
   * @param knowledge
   *          the knowledge of question.knowledgeId, or null if it does not exist
   * @param others
   *          other questions of the same product (only DRAFT and PUBLISHED ones are compared)
   *
   * @return error messages, empty if the question is valid
   */
  public List<String> validate(Question question, Knowledge knowledge, List<Question> others) {
    List<String> errors = new ArrayList<>();
    checkKnowledge(question, knowledge, errors);
    if (question.getType() == null) {
      errors.add("문제 유형을 선택해 주세요.");
    }
    if (question.getDifficulty() == null) {
      errors.add("난이도를 선택해 주세요.");
    }
    if (question.getPoints() < 1 || question.getPoints() > 100) {
      errors.add("배점은 1~100점 사이여야 합니다.");
    }
    if (isBlank(question.getQuestion())) {
      errors.add("문제 문장을 입력해 주세요.");
    }
    if (question.getType() != null) {
      checkAnswer(question, knowledge, errors);
    }
    if (!isBlank(question.getQuestion())) {
      checkSimilarity(question, others, errors);
    }
    return errors;
  }

  private static void checkKnowledge(Question question, Knowledge knowledge, List<String> errors) {
    if (knowledge == null) {
      errors.add("근거 지식을 찾을 수 없습니다.");
    } else if (!knowledge.getProductId().equals(question.getProductId())) {
      errors.add("근거 지식이 이 상품의 지식이 아닙니다.");
    } else if (!knowledge.isVerified()) {
      errors.add("검증되지 않은 지식은 근거로 사용할 수 없습니다.");
    }
  }

  private static void checkAnswer(Question question, Knowledge knowledge, List<String> errors) {
    List<String> options = nonNull(question.getOptions());
    List<String> answer = nonNull(question.getAnswer());
    switch (question.getType()) {
      case MULTIPLE_CHOICE:
        if (options.size() != 4 || options.stream().anyMatch(QuestionValidator::isBlank)) {
          errors.add("객관식은 선택지 4개를 모두 입력해야 합니다.");
        } else if (new HashSet<>(options).size() != 4) {
          errors.add("객관식 선택지 4개는 서로 달라야 합니다.");
        }
        if (answer.size() != 1 || !Set.of("1", "2", "3", "4").contains(answer.get(0))) {
          errors.add("객관식 정답은 1~4 중 하나여야 합니다.");
        }
        break;
      case OX:
        if (answer.size() != 1 || !Set.of("O", "X").contains(answer.get(0))) {
          errors.add("OX 정답은 O 또는 X여야 합니다.");
        }
        break;
      case SHORT_ANSWER:
        if (answer.stream().allMatch(QuestionValidator::isBlank)) {
          errors.add("단답형은 허용 답안을 1개 이상 입력해 주세요.");
        }
        break;
      case ESSAY:
        checkEssay(question, knowledge, answer, errors);
        break;
      default:
        break;
    }
  }

  private static void checkEssay(Question question, Knowledge knowledge, List<String> answer, List<String> errors) {
    if (answer.size() != 1 || isBlank(answer.get(0))) {
      errors.add("서술형은 기준 답안을 입력해 주세요.");
    }
    List<String> concepts = nonNull(question.getKeyConcepts());
    if (concepts.isEmpty()) {
      errors.add("서술형은 필수 개념을 1개 이상 입력해 주세요.");
      return;
    }
    if (knowledge == null) {
      return;
    }
    List<String> known = nonNull(knowledge.getKeyConcepts());
    for (String concept : concepts) {
      if (!known.contains(concept)) {
        errors.add("필수 개념 '" + concept + "'이(가) 근거 지식의 필수 개념에 없습니다.");
      }
    }
  }

  private static void checkSimilarity(Question question, List<Question> others, List<String> errors) {
    Set<String> words = words(question.getQuestion());
    for (Question other : nonNull(others)) {
      boolean sameQuestion = other.getQuestionId() != null && other.getQuestionId().equals(question.getQuestionId());
      boolean compared = other.getStatus() == QuestionStatus.DRAFT || other.getStatus() == QuestionStatus.PUBLISHED;
      if (sameQuestion || !compared) {
        continue;
      }
      double similarity = similarity(words, words(other.getQuestion()));
      if (similarity >= MAX_SIMILARITY) {
        errors.add(
            "문제 #" + other.getQuestionId() + "와(과) 단어 일치율이 " + Math.round(similarity * 100) + "%입니다. 70% 미만이어야 합니다.");
      }
    }
  }

  /**
   * Jaccard similarity of two word sets.
   *
   * @param a
   *          the first word set
   * @param b
   *          the second word set
   *
   * @return 0.0 - 1.0
   */
  public static double similarity(Set<String> a, Set<String> b) {
    if (a.isEmpty() && b.isEmpty()) {
      return 1.0;
    }
    Set<String> intersection = new HashSet<>(a);
    intersection.retainAll(b);
    Set<String> union = new HashSet<>(a);
    union.addAll(b);
    return (double) intersection.size() / union.size();
  }

  /**
   * Splits text into a set of words by spaces. Punctuation at both ends of a word is ignored.
   *
   * @param text
   *          the text
   *
   * @return the words
   */
  public static Set<String> words(String text) {
    if (text == null) {
      return Set.of();
    }
    return Arrays.stream(text.trim().split("\\s+")).map(w -> w.replaceAll("^[\\p{Punct}]+|[\\p{Punct}]+$", ""))
        .filter(w -> !w.isEmpty()).map(String::toLowerCase).collect(Collectors.toSet());
  }

  private static <T> List<T> nonNull(List<T> list) {
    return list == null ? List.of() : list;
  }

  private static boolean isBlank(String text) {
    return text == null || text.isBlank();
  }

}
