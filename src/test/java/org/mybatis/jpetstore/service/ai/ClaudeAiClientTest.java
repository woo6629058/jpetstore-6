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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionType;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.RequestMatcher;
import org.springframework.web.client.RestTemplate;

class ClaudeAiClientTest {

  private MockRestServiceServer server;
  private ClaudeAiClient client;

  @BeforeEach
  void setUp() {
    RestTemplate restTemplate = new RestTemplate();
    server = MockRestServiceServer.bindTo(restTemplate).build();
    client = new ClaudeAiClient(restTemplate, "test-key", "claude-haiku-5-5");
  }

  @Test
  void generatesQuestionsFromForcedToolResult() {
    server.expect(apiCall())
        .andExpect(bodyContains("\"model\":\"claude-haiku-5-5\"", "\"type\":\"tool\"", "\"name\":\"save_questions\"",
            "금붕어 수조", "수온 20~24℃"))
        .andRespond(withSuccess(toolResponse("save_questions",
            "{\"questions\":[{\"question\":\"금붕어의 적정 수온은?\",\"options\":[\"10~14℃\",\"20~24℃\",\"28~30℃\",\"35℃ 이상\"],"
                + "\"correctOption\":\"20~24℃\",\"explanation\":\"적정 수온은 20~24℃이다.\"}]}"),
            MediaType.APPLICATION_JSON));

    List<Question> questions = client.generateQuestions(request(QuestionType.MULTIPLE_CHOICE));

    assertThat(questions).singleElement().satisfies(question -> {
      assertThat(question.getQuestion()).isEqualTo("금붕어의 적정 수온은?");
      assertThat(question.getOptions()).hasSize(4).contains("20~24℃");
      assertThat(question.getAnswer()).containsExactly("2");
      assertThat(question.getPoints()).isEqualTo(10);
      assertThat(question.getProductId()).isEqualTo("FI-FW-02");
      assertThat(question.getKnowledgeId()).isEqualTo(1L);
      assertThat(question.getArea()).isEqualTo(KnowledgeArea.ENVIRONMENT);
    });
    server.verify();
  }

  @Test
  void promptHidesItemIdsAndListsExistingQuestions() {
    Item item = new Item();
    item.setItemId("EST-20");
    item.setAttribute1("Adult Male");
    QuestionGenerationRequest request = request(QuestionType.OX);
    request.setItems(List.of(item));
    request.setExistingQuestions(List.of("금붕어는 담수에서 기른다."));
    server.expect(apiCall()).andExpect(bodyContains("Adult Male", "금붕어는 담수에서 기른다.")).andExpect(
        r -> assertThat(((MockClientHttpRequest) r).getBodyAsString(StandardCharsets.UTF_8)).doesNotContain("EST-20"))
        .andRespond(withSuccess(toolResponse("save_questions", "{\"questions\":[]}"), MediaType.APPLICATION_JSON));

    assertThat(client.generateQuestions(request)).isEmpty();
    server.verify();
  }

  @Test
  void multipleChoiceWithoutMatchingCorrectOptionHasNoAnswer() {
    server.expect(apiCall())
        .andRespond(withSuccess(toolResponse("save_questions",
            "{\"questions\":[{\"question\":\"금붕어의 적정 수온은?\",\"options\":[\"10~14℃\",\"20~24℃\",\"28~30℃\",\"35℃ 이상\"],"
                + "\"correctOption\":\"25℃\",\"explanation\":\"적정 수온은 20~24℃이다.\"}]}"),
            MediaType.APPLICATION_JSON));

    List<Question> questions = client.generateQuestions(request(QuestionType.MULTIPLE_CHOICE));

    assertThat(questions).singleElement().satisfies(question -> assertThat(question.getAnswer()).isEmpty());
  }

  @Test
  void gradesEssayOnlyWithKnownConcepts() {
    server.expect(apiCall()).andExpect(bodyContains("\"name\":\"save_grading\"", "<answer>담수에서 기른다</answer>"))
        .andRespond(withSuccess(
            toolResponse("save_grading",
                "{\"includedConcepts\":[\"담수\",\"없는 개념\"],\"offTopic\":false,\"feedback\":\"담수는 맞지만 수온이 빠졌습니다.\"}"),
            MediaType.APPLICATION_JSON));

    EssayGradingResult result = client.gradeEssay(grading("담수에서 기른다"));

    assertThat(result.getIncludedConcepts()).containsExactly("담수");
    assertThat(result.getMissingConcepts()).containsExactly("수온 20~24℃");
    assertThat(result.isOffTopic()).isFalse();
    assertThat(result.getScore()).isEqualTo(10);
    assertThat(result.getFeedback()).contains("수온");
  }

  @Test
  void offTopicEssayGetsZero() {
    server.expect(apiCall())
        .andRespond(withSuccess(
            toolResponse("save_grading",
                "{\"includedConcepts\":[\"담수\"],\"offTopic\":true,\"feedback\":\"질문과 관계없는 답안입니다.\"}"),
            MediaType.APPLICATION_JSON));

    EssayGradingResult result = client.gradeEssay(grading("오늘 날씨가 좋다"));

    assertThat(result.isOffTopic()).isTrue();
    assertThat(result.getScore()).isZero();
  }

  @Test
  void refusalIsAnError() {
    server.expect(apiCall())
        .andRespond(withSuccess("{\"stop_reason\":\"refusal\",\"content\":[]}", MediaType.APPLICATION_JSON));

    assertThatThrownBy(() -> client.generateQuestions(request(QuestionType.OX)))
        .isInstanceOf(IllegalStateException.class).hasMessageContaining("refusal");
  }

  // custom matchers: MockRestRequestMatchers needs Hamcrest, which is not a dependency of this project
  private static RequestMatcher apiCall() {
    return request -> {
      assertThat(request.getURI()).hasToString(ClaudeAiClient.API_URL);
      assertThat(request.getMethod()).isEqualTo(HttpMethod.POST);
      assertThat(request.getHeaders().getFirst("x-api-key")).isEqualTo("test-key");
      assertThat(request.getHeaders().getFirst("anthropic-version")).isEqualTo(ClaudeAiClient.API_VERSION);
    };
  }

  private static RequestMatcher bodyContains(String... values) {
    return request -> assertThat(((MockClientHttpRequest) request).getBodyAsString(StandardCharsets.UTF_8))
        .contains(values);
  }

  private static String toolResponse(String name, String input) {
    return "{\"stop_reason\":\"tool_use\",\"content\":[{\"type\":\"tool_use\",\"id\":\"toolu_1\",\"name\":\"" + name
        + "\",\"input\":" + input + "}]}";
  }

  private static QuestionGenerationRequest request(QuestionType type) {
    Knowledge knowledge = new Knowledge();
    knowledge.setKnowledgeId(1L);
    knowledge.setProductId("FI-FW-02");
    knowledge.setArea(KnowledgeArea.ENVIRONMENT);
    knowledge.setTitle("금붕어 수조");
    knowledge.setContent("담수에서 기르며 적정 수온은 20~24℃이다.");
    knowledge.setKeyConcepts(List.of("담수", "수온 20~24℃"));
    QuestionGenerationRequest request = new QuestionGenerationRequest();
    request.setKnowledge(knowledge);
    request.setType(type);
    request.setDifficulty(Difficulty.EASY);
    request.setPoints(10);
    request.setCount(1);
    return request;
  }

  private static EssayGradingRequest grading(String answer) {
    EssayGradingRequest request = new EssayGradingRequest();
    request.setQuestion("금붕어 수조 환경을 서술하시오.");
    request.setReferenceAnswer("담수에서 기르고 수온은 20~24℃로 유지한다.");
    request.setKeyConcepts(List.of("담수", "수온 20~24℃"));
    request.setMaxScore(20);
    request.setUserAnswer(answer);
    return request;
  }

}
