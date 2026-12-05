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

import java.util.Date;
import java.util.EnumSet;
import java.util.List;

import org.mybatis.jpetstore.domain.ExamPolicy;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.RiskLevel;
import org.mybatis.jpetstore.domain.StudyLog;
import org.mybatis.jpetstore.mapper.ExamMapper;
import org.mybatis.jpetstore.mapper.ExamPolicyMapper;
import org.mybatis.jpetstore.mapper.KnowledgeMapper;
import org.mybatis.jpetstore.mapper.StudyLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Provides verified study material and records explicit study completion. */
@Service
public class StudyService {

  private final KnowledgeMapper knowledgeMapper;
  private final StudyLogMapper studyLogMapper;
  private final ExamPolicyMapper policyMapper;
  private final ExamMapper examMapper;

  public StudyService(KnowledgeMapper knowledgeMapper, StudyLogMapper studyLogMapper, ExamPolicyMapper policyMapper,
      ExamMapper examMapper) {
    this.knowledgeMapper = knowledgeMapper;
    this.studyLogMapper = studyLogMapper;
    this.policyMapper = policyMapper;
    this.examMapper = examMapper;
  }

  public List<Knowledge> getKnowledge(String productId) {
    return knowledgeMapper.getVerifiedKnowledgeListByProduct(productId);
  }

  public boolean isExamProduct(String productId) {
    EnumSet<KnowledgeArea> areas = EnumSet.noneOf(KnowledgeArea.class);
    for (Knowledge knowledge : getKnowledge(productId)) {
      if (knowledge.isVerified() && productId.equals(knowledge.getProductId()) && knowledge.getArea() != null) {
        areas.add(knowledge.getArea());
      }
    }
    return areas.size() == KnowledgeArea.values().length;
  }

  public void requireExamProduct(String productId) {
    if (!isExamProduct(productId)) {
      throw new IllegalStateException("네 분야의 검증 지식이 준비된 상품만 응시할 수 있습니다.");
    }
  }

  public StudyLog getStudyLog(String userId, String productId) {
    return studyLogMapper.getStudyLog(userId, productId);
  }

  @Transactional
  public void completeStudy(String userId, String productId) {
    examMapper.lockUser(userId);
    requireExamProduct(productId);
    if (getStudyLog(userId, productId) == null) {
      StudyLog log = new StudyLog();
      log.setUserId(userId);
      log.setProductId(productId);
      log.setCompletedAt(new Date());
      studyLogMapper.insertStudyLog(log);
    }
  }

  public ExamPolicy getPolicy(String productId) {
    ExamPolicy policy = policyMapper.getExamPolicy(productId);
    if (policy == null) {
      policy = new ExamPolicy();
      policy.setProductId(productId);
      policy.setRiskLevel(RiskLevel.NORMAL);
    }
    if (policy.getRiskLevel() == null) {
      throw new IllegalStateException("시험 정책을 확인해 주세요.");
    }
    ExamPolicy effective = new ExamPolicy();
    effective.setProductId(policy.getProductId());
    effective.setRiskLevel(policy.getRiskLevel());
    effective.setAreaWeights(policy.getAreaWeights());
    int defaultPassScore = switch (policy.getRiskLevel()) {
      case NORMAL -> 70;
      case CAUTION -> 75;
      case HIGH_RISK -> 90;
    };
    // FR-07: the pass score is a setting (pet_exam_policy.pass_score); the risk level default is used only when unset
    effective.setPassScore(
        policy.getPassScore() >= 1 && policy.getPassScore() <= 100 ? policy.getPassScore() : defaultPassScore);
    return effective;
  }
}
