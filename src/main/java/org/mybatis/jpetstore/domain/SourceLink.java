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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * One source of a knowledge entry, shown as its publisher name with a link.
 */
public class SourceLink implements Serializable {

  private static final long serialVersionUID = 1L;

  private final String label;
  private final String url;

  public SourceLink(String label, String url) {
    this.label = label;
    this.url = url;
  }

  public String getLabel() {
    return label;
  }

  public String getUrl() {
    return url;
  }

  /**
   * Splits "VCA https://... ; MSD Vet Manual https://..." into links.
   */
  public static List<SourceLink> parse(String source) {
    List<SourceLink> links = new ArrayList<>();
    if (source == null) {
      return links;
    }
    for (String part : source.split(";")) {
      String text = part.trim();
      if (text.isEmpty()) {
        continue;
      }
      int start = text.indexOf("http://");
      if (start < 0) {
        start = text.indexOf("https://");
      }
      if (start < 0) {
        links.add(new SourceLink(text, null));
        continue;
      }
      String url = text.substring(start).split("\\s+")[0];
      String label = text.substring(0, start).trim();
      if (label.isEmpty()) {
        label = host(url);
      }
      links.add(new SourceLink(label, url));
    }
    return links;
  }

  private static String host(String url) {
    String rest = url.substring(url.indexOf("//") + 2);
    int slash = rest.indexOf('/');
    String host = slash < 0 ? rest : rest.substring(0, slash);
    return host.startsWith("www.") ? host.substring(4) : host;
  }
}
