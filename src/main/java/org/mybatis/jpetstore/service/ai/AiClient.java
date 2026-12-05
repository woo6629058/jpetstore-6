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

import java.util.List;

import org.mybatis.jpetstore.domain.Question;

/**
 * Client for the generative AI API.
 * <p>
 * Use this interface instead of calling the API directly. {@link AiClientConfig} picks {@link ClaudeAiClient} when
 * ANTHROPIC_API_KEY is set, otherwise {@link MockAiClient}.
 */
public interface AiClient {

  /**
   * Generates question drafts. The caller validates them before saving as DRAFT.
   *
   * @param request
   *          the request
   *
   * @return the generated questions (not saved)
   */
  List<Question> generateQuestions(QuestionGenerationRequest request);

  /**
   * Grades an essay answer.
   *
   * @param request
   *          the request
   *
   * @return the grading result
   */
  EssayGradingResult gradeEssay(EssayGradingRequest request);

}
