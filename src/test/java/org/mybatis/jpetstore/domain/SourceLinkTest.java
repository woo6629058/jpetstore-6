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
package org.mybatis.jpetstore.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class SourceLinkTest {

  @Test
  void splitsPublisherNamesAndUrls() {
    List<SourceLink> links = SourceLink
        .parse("VCA https://vcahospitals.com/a ; SPCA New Zealand https://www.spca.nz/b ; https://www.aav.org/c");

    assertThat(links).extracting(SourceLink::getLabel).containsExactly("VCA", "SPCA New Zealand", "aav.org");
    assertThat(links).extracting(SourceLink::getUrl).containsExactly("https://vcahospitals.com/a",
        "https://www.spca.nz/b", "https://www.aav.org/c");
  }

  @Test
  void keepsTextWithoutUrlAndIgnoresEmptyParts() {
    List<SourceLink> links = SourceLink.parse("농림축산식품부 동물보호법 ; ");

    assertThat(links).extracting(SourceLink::getLabel).containsExactly("농림축산식품부 동물보호법");
    assertThat(links.get(0).getUrl()).isNull();
    assertThat(SourceLink.parse(null)).isEmpty();
  }
}
