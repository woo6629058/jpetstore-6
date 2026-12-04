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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.Importance;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = MapperTestContext.class)
@Transactional
class KnowledgeMapperTest {

  @Autowired
  private KnowledgeMapper mapper;

  @Test
  void getKnowledge() {
    Knowledge knowledge = mapper.getKnowledge(1);

    assertThat(knowledge.getProductId()).isEqualTo("FI-FW-02");
    assertThat(knowledge.getArea()).isEqualTo(KnowledgeArea.ENVIRONMENT);
    assertThat(knowledge.getImportance()).isEqualTo(Importance.NORMAL);
    assertThat(knowledge.getKeyConcepts()).containsExactly("수조 크기(1마리당 100L 이상)", "담수", "수온 20~24℃");
    assertThat(knowledge.isVerified()).isTrue();
  }

  @Test
  void getVerifiedKnowledgeListByProduct() {
    List<Knowledge> list = mapper.getVerifiedKnowledgeListByProduct("FI-FW-02");

    assertThat(list).extracting(Knowledge::getArea).containsExactly(KnowledgeArea.ENVIRONMENT, KnowledgeArea.DAILY_CARE,
        KnowledgeArea.LONG_ABSENCE, KnowledgeArea.RESPONSIBILITY);
  }

  @Test
  void insertKnowledgeExceptUnverified() {
    Knowledge knowledge = new Knowledge();
    knowledge.setProductId("FI-FW-02");
    knowledge.setArea(KnowledgeArea.DAILY_CARE);
    knowledge.setTitle("검증 전 지식");
    knowledge.setContent("내용");
    knowledge.setImportance(Importance.LOW);
    knowledge.setDifficulty(Difficulty.EASY);
    knowledge.setVerified(false);

    mapper.insertKnowledge(knowledge);

    assertThat(knowledge.getKnowledgeId()).isNotNull();
    assertThat(mapper.getKnowledge(knowledge.getKnowledgeId()).getTitle()).isEqualTo("검증 전 지식");
    assertThat(mapper.getVerifiedKnowledgeListByProduct("FI-FW-02")).hasSize(4);
  }

}
