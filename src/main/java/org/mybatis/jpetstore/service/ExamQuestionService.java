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
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.mybatis.jpetstore.domain.ExamPolicy;
import org.mybatis.jpetstore.domain.ExamQuestion;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionStatus;
import org.mybatis.jpetstore.domain.QuestionType;
import org.mybatis.jpetstore.domain.RiskLevel;
import org.mybatis.jpetstore.mapper.QuestionMapper;
import org.springframework.stereotype.Service;

/** Selects published questions and allocates exactly 100 points across policy areas. */
@Service
public class ExamQuestionService {

  private final QuestionMapper questionMapper;

  public ExamQuestionService(QuestionMapper questionMapper) {
    this.questionMapper = questionMapper;
  }

  /**
   * Composes an exam without member history (preparation checks).
   *
   * @param policy
   *          the effective policy
   * @param knowledge
   *          verified knowledge of the product
   *
   * @return question snapshots (not saved)
   */
  public List<ExamQuestion> compose(ExamPolicy policy, List<Knowledge> knowledge) {
    return compose(policy, knowledge, Map.of());
  }

  /**
   * Composes an exam. Questions the member has not seen come first, then the ones given longest ago (FR-05).
   *
   * @param policy
   *          the effective policy
   * @param knowledge
   *          verified knowledge of the product
   * @param lastUsed
   *          bank question id to the latest time it was given to the member
   *
   * @return question snapshots (not saved)
   */
  public List<ExamQuestion> compose(ExamPolicy policy, List<Knowledge> knowledge, Map<Long, Date> lastUsed) {
    Map<Long, Knowledge> sources = knowledge.stream().collect(Collectors.toMap(Knowledge::getKnowledgeId, k -> k));
    List<Question> bank = questionMapper.getPublishedQuestionListByProduct(policy.getProductId());
    Map<KnowledgeArea, Integer> weights = weights(policy);
    Map<KnowledgeArea, List<Question>> essays = new EnumMap<>(KnowledgeArea.class);
    Map<KnowledgeArea, List<Question>> others = new EnumMap<>(KnowledgeArea.class);
    for (KnowledgeArea area : KnowledgeArea.values()) {
      List<Question> available = bank.stream().filter(q -> q.getArea() == area && valid(q, policy, sources))
          .collect(Collectors.toCollection(ArrayList::new));
      Collections.shuffle(available);
      // FR-05: questions the member has not seen come first, then the ones given longest ago
      available.sort(Comparator.comparingLong(
          q -> lastUsed.containsKey(q.getQuestionId()) ? lastUsed.get(q.getQuestionId()).getTime() : Long.MIN_VALUE));
      essays.put(area, available.stream().filter(q -> q.getType() == QuestionType.ESSAY)
          .collect(Collectors.toCollection(ArrayList::new)));
      others.put(area, available.stream().filter(q -> q.getType() != QuestionType.ESSAY)
          .collect(Collectors.toCollection(ArrayList::new)));
    }
    Set<KnowledgeArea> essayAreas = essayAreas(policy.getRiskLevel(), essays, others);
    List<ExamQuestion> result = new ArrayList<>();
    for (KnowledgeArea area : KnowledgeArea.values()) {
      boolean withEssay = essayAreas.contains(area);
      int availableCount = others.get(area).size() + (withEssay ? 1 : 0);
      int requiredCount = requiredCount(policy.getRiskLevel(), area);
      if (availableCount < requiredCount) {
        throw new IllegalStateException(area.getLabel() + " 분야의 발행 문제가 부족합니다.");
      }
      int count = area == KnowledgeArea.RESPONSIBILITY ? requiredCount : Math.min(2, availableCount);
      if (weights.get(area) < count) {
        throw new IllegalStateException(area.getLabel() + " 분야의 배점은 문항 수 이상이어야 합니다.");
      }
      List<Question> selected = new ArrayList<>();
      if (withEssay) {
        selected.add(essays.get(area).get(0));
      }
      selected.addAll(others.get(area).subList(0, count - selected.size()));
      // the area's points are split equally; the remainder goes to the last questions
      int base = weights.get(area) / selected.size();
      int remainder = weights.get(area) % selected.size();
      for (int i = 0; i < selected.size(); i++) {
        ExamQuestion snapshot = snapshot(selected.get(i));
        snapshot.setSeq(result.size() + 1);
        snapshot.setPoints(base + (i >= selected.size() - remainder ? 1 : 0));
        result.add(snapshot);
      }
    }
    return result;
  }

  /**
   * Lists how many more questions must be published before an exam can be composed, ex. "책임구매: 3개 · 서술형 1개", "생활환경:
   * 1개". An empty list means the published questions are enough (compose still makes the final check).
   *
   * @param policy
   *          the effective policy
   * @param knowledge
   *          verified knowledge of the product
   *
   * @return the shortages, empty if none
   */
  public List<String> getShortages(ExamPolicy policy, List<Knowledge> knowledge) {
    Map<Long, Knowledge> sources = knowledge.stream().collect(Collectors.toMap(Knowledge::getKnowledgeId, k -> k));
    Map<KnowledgeArea, Integer> essays = new EnumMap<>(KnowledgeArea.class);
    Map<KnowledgeArea, Integer> others = new EnumMap<>(KnowledgeArea.class);
    for (Question question : questionMapper.getPublishedQuestionListByProduct(policy.getProductId())) {
      if (valid(question, policy, sources)) {
        (question.getType() == QuestionType.ESSAY ? essays : others).merge(question.getArea(), 1, Integer::sum);
      }
    }
    RiskLevel risk = policy.getRiskLevel();
    boolean responsibilityEssayMissing = risk != RiskLevel.NORMAL
        && essays.getOrDefault(KnowledgeArea.RESPONSIBILITY, 0) == 0;
    boolean otherEssayMissing = risk == RiskLevel.HIGH_RISK && Arrays.stream(KnowledgeArea.values())
        .noneMatch(area -> area != KnowledgeArea.RESPONSIBILITY && essays.getOrDefault(area, 0) > 0);
    boolean anyEssayMissing = risk == RiskLevel.NORMAL && essays.isEmpty();
    List<KnowledgeArea> order = new ArrayList<>(List.of(KnowledgeArea.values()));
    order.remove(KnowledgeArea.RESPONSIBILITY);
    order.add(0, KnowledgeArea.RESPONSIBILITY);
    List<String> result = new ArrayList<>();
    for (KnowledgeArea area : order) {
      int available = others.getOrDefault(area, 0) + Math.min(1, essays.getOrDefault(area, 0));
      int missing = Math.max(0, requiredCount(risk, area) - available);
      boolean essayMissing = area == KnowledgeArea.RESPONSIBILITY && responsibilityEssayMissing;
      if (missing > 0 && essayMissing) {
        result.add(area.getLabel() + ": " + missing + "개 · 서술형 1개");
      } else if (missing > 0) {
        result.add(area.getLabel() + ": " + missing + "개");
      } else if (essayMissing) {
        result.add(area.getLabel() + ": 서술형 1개");
      }
    }
    if (otherEssayMissing) {
      result.add(KnowledgeArea.RESPONSIBILITY.getLabel() + " 외 분야: 서술형 1개");
    }
    if (anyEssayMissing) {
      result.add("전체 분야: 서술형 1개");
    }
    return result;
  }

  private static int requiredCount(RiskLevel risk, KnowledgeArea area) {
    if (area != KnowledgeArea.RESPONSIBILITY) {
      return 1;
    }
    return switch (risk) {
      case NORMAL -> 2;
      case CAUTION -> 3;
      case HIGH_RISK -> 4;
    };
  }

  /**
   * Picks the areas that get exactly one essay each. NORMAL: one essay in any area. CAUTION: one essay in
   * RESPONSIBILITY. HIGH_RISK: one essay in RESPONSIBILITY and one in another area.
   */
  private Set<KnowledgeArea> essayAreas(RiskLevel risk, Map<KnowledgeArea, List<Question>> essays,
      Map<KnowledgeArea, List<Question>> others) {
    Set<KnowledgeArea> result = EnumSet.noneOf(KnowledgeArea.class);
    if (risk != RiskLevel.NORMAL) {
      if (essays.get(KnowledgeArea.RESPONSIBILITY).isEmpty()) {
        throw new IllegalStateException(KnowledgeArea.RESPONSIBILITY.getLabel() + " 분야의 서술형 발행 문제가 부족합니다.");
      }
      result.add(KnowledgeArea.RESPONSIBILITY);
    }
    if (risk != RiskLevel.CAUTION) {
      List<KnowledgeArea> candidates = Arrays.stream(KnowledgeArea.values())
          .filter(area -> risk == RiskLevel.NORMAL || area != KnowledgeArea.RESPONSIBILITY)
          .filter(area -> !essays.get(area).isEmpty()).collect(Collectors.toCollection(ArrayList::new));
      if (candidates.isEmpty()) {
        throw new IllegalStateException(risk == RiskLevel.NORMAL ? "서술형 발행 문제가 부족합니다."
            : KnowledgeArea.RESPONSIBILITY.getLabel() + " 외 분야의 서술형 발행 문제가 부족합니다.");
      }
      Collections.shuffle(candidates);
      // an area that has only essays must take its essay
      candidates.sort(Comparator.comparing(area -> !others.get(area).isEmpty()));
      result.add(candidates.get(0));
    }
    return result;
  }

  private Map<KnowledgeArea, Integer> weights(ExamPolicy policy) {
    Map<KnowledgeArea, Integer> result = new EnumMap<>(KnowledgeArea.class);
    for (KnowledgeArea area : KnowledgeArea.values()) {
      result.put(area, policy.getRiskLevel() == RiskLevel.NORMAL ? 25 : 20);
    }
    if (policy.getRiskLevel() == RiskLevel.CAUTION) {
      result.put(KnowledgeArea.ENVIRONMENT, 23);
      result.put(KnowledgeArea.DAILY_CARE, 23);
      result.put(KnowledgeArea.LONG_ABSENCE, 23);
      result.put(KnowledgeArea.RESPONSIBILITY, 31);
    } else if (policy.getRiskLevel() == RiskLevel.HIGH_RISK) {
      result.put(KnowledgeArea.RESPONSIBILITY, 40);
    }
    if (policy.getAreaWeights() != null && !policy.getAreaWeights().isBlank()) {
      result.clear();
      try {
        for (String entry : policy.getAreaWeights().split("\\|")) {
          String[] pair = entry.split(":");
          if (pair.length != 2 || result.put(KnowledgeArea.valueOf(pair[0]), Integer.parseInt(pair[1])) != null) {
            throw new IllegalArgumentException();
          }
        }
      } catch (IllegalArgumentException exception) {
        throw new IllegalStateException("분야별 배점 정책을 확인해 주세요.", exception);
      }
    }
    if (result.size() != KnowledgeArea.values().length || result.values().stream().anyMatch(p -> p < 1 || p > 100)
        || result.values().stream().mapToInt(Integer::intValue).sum() != 100
        || policy.getRiskLevel() == RiskLevel.HIGH_RISK && result.get(KnowledgeArea.RESPONSIBILITY) < 40) {
      throw new IllegalStateException("모든 분야에 배점이 있어야 하며 총점은 100점이어야 합니다.");
    }
    return result;
  }

  private boolean valid(Question q, ExamPolicy policy, Map<Long, Knowledge> sources) {
    Knowledge source = sources.get(q.getKnowledgeId());
    if (source == null || !source.isVerified() || !policy.getProductId().equals(source.getProductId())
        || !policy.getProductId().equals(q.getProductId()) || source.getArea() != q.getArea()
        || q.getStatus() != QuestionStatus.PUBLISHED || q.getType() == null || q.getDifficulty() == null
        || q.getQuestion() == null || q.getQuestion().isBlank() || q.getPoints() <= 0 || q.getAnswer() == null
        || q.getAnswer().isEmpty() || q.getAnswer().stream().anyMatch(a -> a == null || a.isBlank())) {
      return false;
    }
    if (q.getType() == QuestionType.MULTIPLE_CHOICE) {
      return q.getOptions() != null && q.getOptions().size() == 4
          && q.getOptions().stream().allMatch(o -> o != null && !o.isBlank())
          && new HashSet<>(q.getOptions()).size() == 4 && q.getAnswer().size() == 1
          && Set.of("1", "2", "3", "4").contains(q.getAnswer().get(0));
    }
    if (q.getType() == QuestionType.OX) {
      return q.getAnswer().size() == 1 && Set.of("O", "X").contains(q.getAnswer().get(0));
    }
    if (q.getType() == QuestionType.ESSAY) {
      return q.getKeyConcepts() != null && !q.getKeyConcepts().isEmpty()
          && q.getKeyConcepts().stream().allMatch(c -> c != null && !c.isBlank()) && source.getKeyConcepts() != null
          && source.getKeyConcepts().containsAll(q.getKeyConcepts());
    }
    return true;
  }

  private ExamQuestion snapshot(Question original) {
    ExamQuestion copy = new ExamQuestion();
    copy.setQuestionId(original.getQuestionId());
    copy.setKnowledgeId(original.getKnowledgeId());
    copy.setArea(original.getArea());
    copy.setType(original.getType());
    copy.setDifficulty(original.getDifficulty());
    copy.setQuestion(original.getQuestion());
    copy.setOptions(original.getOptions() == null ? List.of() : new ArrayList<>(original.getOptions()));
    copy.setAnswer(new ArrayList<>(original.getAnswer()));
    copy.setKeyConcepts(original.getKeyConcepts() == null ? List.of() : new ArrayList<>(original.getKeyConcepts()));
    copy.setExplanation(original.getExplanation());
    return copy;
  }
}
