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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionType;

class MockAiClientTest {

  private final MockAiClient client = new MockAiClient();

  @Test
  void generateQuestions() {
    Knowledge knowledge = new Knowledge();
    knowledge.setKnowledgeId(1L);
    knowledge.setProductId("FI-FW-02");
    knowledge.setArea(KnowledgeArea.ENVIRONMENT);
    knowledge.setTitle("금붕어 사육 수조 환경");
    knowledge.setContent("여과기가 있는 넓은 수조가 필요하다. 물잡이를 거친다.");
    knowledge.setKeyConcepts(List.of("여과기", "물잡이"));
    QuestionGenerationRequest request = new QuestionGenerationRequest();
    request.setKnowledge(knowledge);
    request.setType(QuestionType.MULTIPLE_CHOICE);
    request.setDifficulty(Difficulty.EASY);
    request.setPoints(10);
    request.setCount(2);

    List<Question> questions = client.generateQuestions(request);

    assertThat(questions).hasSize(2);
    assertThat(questions.get(0).getOptions()).hasSize(4);
    assertThat(questions.get(0).getAnswer()).containsExactly("1");
    assertThat(questions.get(0).getKnowledgeId()).isEqualTo(1L);
    assertThat(questions.get(0).getPoints()).isEqualTo(10);
  }

  @Test
  void gradeEssay() {
    EssayGradingRequest request = new EssayGradingRequest();
    request.setKeyConcepts(List.of("소량 급여", "부분 환수"));
    request.setMaxScore(10);
    request.setUserAnswer("먹이는 소량급여하고 매주 물을 갈아준다.");

    EssayGradingResult result = client.gradeEssay(request);

    assertThat(result.getIncludedConcepts()).containsExactly("소량 급여");
    assertThat(result.getMissingConcepts()).containsExactly("부분 환수");
    assertThat(result.getScore()).isEqualTo(5);
    assertThat(result.isOffTopic()).isFalse();
  }

  @Test
  void gradeEmptyEssayAsOffTopic() {
    EssayGradingRequest request = new EssayGradingRequest();
    request.setKeyConcepts(List.of("소량 급여"));
    request.setMaxScore(10);
    request.setUserAnswer(" ");

    EssayGradingResult result = client.gradeEssay(request);

    assertThat(result.getScore()).isZero();
    assertThat(result.isOffTopic()).isTrue();
  }

}
