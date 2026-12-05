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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Chooses the {@link AiClient}. With the ANTHROPIC_API_KEY environment variable the real Claude API is used, otherwise
 * {@link MockAiClient}.
 */
@Configuration
public class AiClientConfig {

  static final String DEFAULT_MODEL = "claude-haiku-5-5";

  private static final Logger log = LoggerFactory.getLogger(AiClientConfig.class);

  @Bean
  public AiClient aiClient(Environment env) {
    String apiKey = env.getProperty("ANTHROPIC_API_KEY", "").trim();
    if (apiKey.isEmpty()) {
      log.info("ANTHROPIC_API_KEY is not set. Using MockAiClient.");
      return new MockAiClient();
    }
    String model = env.getProperty("ANTHROPIC_MODEL", DEFAULT_MODEL).trim();
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(10_000);
    factory.setReadTimeout(60_000);
    log.info("Using Claude API ({}).", model);
    return new ClaudeAiClient(new RestTemplate(factory), apiKey, model);
  }

}
