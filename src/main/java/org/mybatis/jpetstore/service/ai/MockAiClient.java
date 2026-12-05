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

import java.util.ArrayList;
import java.util.List;

import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionType;

/**
 * AI client for development and tests. Returns fixed results without calling the API.
 * <p>
 * Questions are made from the knowledge text (a different sentence and wording for each question). Essays are graded by
 * checking whether each key concept appears in the answer (spaces ignored).
 */
public class MockAiClient implements AiClient {

  private static final List<String> CHOICE_TEMPLATES = List.of("'%s'에 대한 설명으로 옳은 것은?", "다음 중 %s 관련 내용으로 알맞은 것을 고르시오.",
      "%s에 대해 보호자가 알아야 할 사실은 무엇인가?");
  private static final List<String> ESSAY_TEMPLATES = List.of("'%s'에 대해 설명하시오.", "%s 관련하여 보호자가 해야 할 일을 서술하시오.",
      "%s의 핵심 내용을 근거와 함께 적으시오.");

  @Override
  public List<Question> generateQuestions(QuestionGenerationRequest request) {
    Knowledge knowledge = request.getKnowledge();
    List<String> concepts = knowledge.getKeyConcepts() == null ? List.of() : knowledge.getKeyConcepts();
    List<String> sentences = sentences(knowledge.getContent());
    List<Question> questions = new ArrayList<>();
    for (int i = 0; i < request.getCount(); i++) {
      Question question = new Question();
      question.setProductId(knowledge.getProductId());
      question.setKnowledgeId(knowledge.getKnowledgeId());
      question.setArea(knowledge.getArea());
      question.setType(request.getType());
      question.setDifficulty(request.getDifficulty());
      question.setPoints(request.getPoints());
      question.setExplanation(knowledge.getContent());
      String sentence = sentences.get(i % sentences.size());
      String prefix = "[Mock " + (i + 1) + "] ";
      QuestionType type = request.getType();
      if (type == QuestionType.MULTIPLE_CHOICE) {
        String template = CHOICE_TEMPLATES.get(i % CHOICE_TEMPLATES.size());
        question.setQuestion(prefix + template.formatted(knowledge.getTitle()));
        question.setOptions(List.of(sentence, "특별히 관리하지 않아도 된다.", "어떤 환경에서도 기를 수 있다.", "입양 전에 알아볼 내용이 없다."));
        question.setAnswer(List.of("1"));
      } else if (type == QuestionType.OX) {
        question.setQuestion(prefix + sentence);
        question.setAnswer(List.of("O"));
      } else if (type == QuestionType.SHORT_ANSWER) {
        question.setQuestion(prefix + "'" + knowledge.getTitle() + "'에서 " + (i + 1) + "번째로 중요한 개념을 쓰시오.");
        question.setAnswer(concepts.isEmpty() ? List.of("mock") : new ArrayList<>(concepts));
      } else {
        question.setQuestion(prefix + ESSAY_TEMPLATES.get(i % ESSAY_TEMPLATES.size()).formatted(knowledge.getTitle()));
        question.setAnswer(List.of(knowledge.getContent()));
        question.setKeyConcepts(new ArrayList<>(concepts));
      }
      questions.add(question);
    }
    return questions;
  }

  @Override
  public EssayGradingResult gradeEssay(EssayGradingRequest request) {
    String answer = request.getUserAnswer() == null ? "" : request.getUserAnswer().replaceAll("\\s", "");
    List<String> concepts = request.getKeyConcepts() == null ? List.of() : request.getKeyConcepts();
    List<String> included = new ArrayList<>();
    List<String> missing = new ArrayList<>();
    for (String concept : concepts) {
      if (!answer.isEmpty() && answer.contains(concept.replaceAll("\\s", ""))) {
        included.add(concept);
      } else {
        missing.add(concept);
      }
    }
    EssayGradingResult result = new EssayGradingResult();
    result.setIncludedConcepts(included);
    result.setMissingConcepts(missing);
    result.setOffTopic(answer.isEmpty() || !concepts.isEmpty() && included.isEmpty());
    result.setScore(
        concepts.isEmpty() || result.isOffTopic() ? 0 : request.getMaxScore() * included.size() / concepts.size());
    result.setFeedback(missing.isEmpty() ? "[Mock] 필수 개념을 모두 포함했습니다." : "[Mock] 누락된 개념: " + String.join(", ", missing));
    return result;
  }

  private static List<String> sentences(String text) {
    if (text == null || text.isBlank()) {
      return List.of("");
    }
    List<String> result = new ArrayList<>();
    for (String sentence : text.trim().split("(?<=\\.)\\s+")) {
      if (!sentence.isBlank()) {
        result.add(sentence.trim());
      }
    }
    return result.isEmpty() ? List.of(text.trim()) : result;
  }

}
