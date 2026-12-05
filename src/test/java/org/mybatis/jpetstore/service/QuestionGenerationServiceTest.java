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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.KnowledgeArea;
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
import org.mybatis.jpetstore.service.ai.MockAiClient;

@ExtendWith(MockitoExtension.class)
class QuestionGenerationServiceTest {

  @Mock
  private QuestionMapper questionMapper;
  @Mock
  private KnowledgeMapper knowledgeMapper;
  @Mock
  private ProductMapper productMapper;
  @Mock
  private CategoryMapper categoryMapper;
  @Mock
  private ItemMapper itemMapper;
  @Mock
  private AiClient failingAiClient;

  private QuestionGenerationService service;

  @BeforeEach
  void setUp() {
    service = service(new MockAiClient());
    Product product = new Product();
    product.setProductId("FI-FW-02");
    product.setCategoryId("FISH");
    lenient().when(productMapper.getProduct("FI-FW-02")).thenReturn(product);
    lenient().when(knowledgeMapper.getKnowledge(1L)).thenReturn(knowledge());
    lenient().when(questionMapper.getQuestionList("FI-FW-02", null, null, null)).thenReturn(new ArrayList<>());
  }

  @Test
  void savesValidDraftsAsAiDraft() {
    GenerationResult result = service.generate("FI-FW-02", 1L, QuestionType.MULTIPLE_CHOICE, Difficulty.NORMAL, 10, 2);

    assertThat(result.isFailed()).isFalse();
    assertThat(result.getRejectedDrafts()).isEmpty();
    assertThat(result.getSavedQuestions()).hasSize(2).allSatisfy(question -> {
      assertThat(question.getStatus()).isEqualTo(QuestionStatus.DRAFT);
      assertThat(question.getSourceType()).isEqualTo(SourceType.AI);
      assertThat(question.getArea()).isEqualTo(KnowledgeArea.ENVIRONMENT);
      assertThat(question.getCreatedAt()).isNotNull();
    });
    verify(questionMapper, times(2)).insertQuestion(any(Question.class));
  }

  @Test
  void rejectsDraftThatDoesNotFollowTheRequest() {
    AiClient wrongPoints = new MockAiClient() {
      @Override
      public List<Question> generateQuestions(org.mybatis.jpetstore.service.ai.QuestionGenerationRequest request) {
        List<Question> drafts = super.generateQuestions(request);
        drafts.get(0).setPoints(50);
        return drafts;
      }
    };

    GenerationResult result = service(wrongPoints).generate("FI-FW-02", 1L, QuestionType.OX, Difficulty.EASY, 10, 1);

    assertThat(result.getSavedQuestions()).isEmpty();
    assertThat(result.getRejectedDrafts()).singleElement()
        .satisfies(rejected -> assertThat(rejected.getErrors()).contains("배점이 요청과 다릅니다."));
    verify(questionMapper, never()).insertQuestion(any());
  }

  @Test
  void rejectsSimilarDraftInTheSameBatch() {
    Question existing = new Question();
    existing.setQuestionId(5L);
    existing.setStatus(QuestionStatus.PUBLISHED);
    existing.setQuestion("[Mock 1] 'Tank'에 대한 설명으로 옳은 것은?");
    when(questionMapper.getQuestionList("FI-FW-02", null, null, null)).thenReturn(new ArrayList<>(List.of(existing)));

    GenerationResult result = service.generate("FI-FW-02", 1L, QuestionType.MULTIPLE_CHOICE, Difficulty.NORMAL, 10, 1);

    assertThat(result.getRejectedDrafts()).singleElement()
        .satisfies(rejected -> assertThat(rejected.getErrors().get(0)).startsWith("문제 #5와(과) 단어 일치율이"));
  }

  @Test
  void checksRequestAndKnowledge() {
    assertThat(service.generate("FI-FW-02", 1L, QuestionType.OX, Difficulty.EASY, 10, 11).getError())
        .isEqualTo("생성 개수는 1~10개 사이여야 합니다.");
    assertThat(service.generate("FI-FW-02", 2L, QuestionType.OX, Difficulty.EASY, 10, 1).getError())
        .isEqualTo("이 상품의 검증된 지식을 선택해 주세요.");
    assertThat(service.generate("NONE", 1L, QuestionType.OX, Difficulty.EASY, 10, 1).getError())
        .isEqualTo("상품을 찾을 수 없습니다.");
  }

  @Test
  void showsErrorWhenAiFails() {
    when(failingAiClient.generateQuestions(any())).thenThrow(new IllegalStateException("timeout"));

    GenerationResult result = service(failingAiClient).generate("FI-FW-02", 1L, QuestionType.OX, Difficulty.EASY, 10,
        1);

    assertThat(result.getError()).startsWith("AI 초안 생성에 실패했습니다.");
    verify(questionMapper, never()).insertQuestion(any());
  }

  private QuestionGenerationService service(AiClient aiClient) {
    return new QuestionGenerationService(aiClient, new QuestionValidator(), questionMapper, knowledgeMapper,
        productMapper, categoryMapper, itemMapper);
  }

  private static Knowledge knowledge() {
    Knowledge knowledge = new Knowledge();
    knowledge.setKnowledgeId(1L);
    knowledge.setProductId("FI-FW-02");
    knowledge.setArea(KnowledgeArea.ENVIRONMENT);
    knowledge.setTitle("Tank");
    knowledge.setContent("여과기가 있는 넓은 수조가 필요하다. 물잡이를 거친 뒤 물고기를 넣는다. 수온은 20~24℃로 유지한다.");
    knowledge.setKeyConcepts(List.of("여과기", "물잡이", "수온"));
    knowledge.setVerified(true);
    return knowledge;
  }

}
