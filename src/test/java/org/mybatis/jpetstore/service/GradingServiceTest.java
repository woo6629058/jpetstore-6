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

import java.util.List;

import org.junit.jupiter.api.Test;

class GradingServiceTest {

  private static final List<String> FRESH_WATER = List.of("담수", "민물");

  @Test
  void shortAnswerAcceptsExactAndSentenceEndingWithAnswer() {
    assertThat(GradingService.shortAnswerMatches(FRESH_WATER, "민물")).isTrue();
    assertThat(GradingService.shortAnswerMatches(FRESH_WATER, " 담 수 ")).isTrue();
    assertThat(GradingService.shortAnswerMatches(FRESH_WATER, "바닷물이 아닌 민물")).isTrue();
    assertThat(GradingService.shortAnswerMatches(FRESH_WATER, "민물입니다.")).isTrue();
    assertThat(GradingService.shortAnswerMatches(FRESH_WATER, "담수예요")).isTrue();
  }

  @Test
  void shortAnswerRejectsOtherAnswers() {
    assertThat(GradingService.shortAnswerMatches(FRESH_WATER, "민물이 아닌 바닷물")).isFalse();
    assertThat(GradingService.shortAnswerMatches(FRESH_WATER, "해수")).isFalse();
    assertThat(GradingService.shortAnswerMatches(FRESH_WATER, "")).isFalse();
    assertThat(GradingService.shortAnswerMatches(FRESH_WATER, null)).isFalse();
  }
}
