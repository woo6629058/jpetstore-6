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
package org.mybatis.jpetstore.mapper.typehandler;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class StringListTypeHandlerTest {

  @Test
  void joinSkipsBlankValues() {
    assertThat(StringListTypeHandler.join(List.of("여과기", " ", " 물잡이 "))).isEqualTo("여과기|물잡이");
    assertThat(StringListTypeHandler.join(List.of())).isNull();
  }

  @Test
  void splitTrimsValues() {
    assertThat(StringListTypeHandler.split("여과기| 넓은 수조 |물잡이")).containsExactly("여과기", "넓은 수조", "물잡이");
    assertThat(StringListTypeHandler.split("")).isEmpty();
    assertThat(StringListTypeHandler.split(null)).isNull();
  }

}
