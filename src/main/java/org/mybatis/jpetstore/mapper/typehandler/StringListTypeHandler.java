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

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

/**
 * Stores a list of strings as one text column separated by "|" (ex. "여과기|넓은 수조|물잡이").
 * <p>
 * Registered for every {@code List<String>} property of the domain classes.
 */
@MappedTypes(List.class)
public class StringListTypeHandler extends BaseTypeHandler<List<String>> {

  /** The separator. */
  public static final String SEPARATOR = "|";

  @Override
  public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType)
      throws SQLException {
    ps.setString(i, join(parameter));
  }

  @Override
  public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
    return split(rs.getString(columnName));
  }

  @Override
  public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
    return split(rs.getString(columnIndex));
  }

  @Override
  public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
    return split(cs.getString(columnIndex));
  }

  /**
   * Joins values with the separator. Blank values are skipped.
   *
   * @param values
   *          the values
   *
   * @return the joined text, or null if there is no value
   */
  public static String join(List<String> values) {
    String text = values.stream().filter(v -> v != null && !v.isBlank()).map(String::trim)
        .collect(Collectors.joining(SEPARATOR));
    return text.isEmpty() ? null : text;
  }

  /**
   * Splits text with the separator.
   *
   * @param text
   *          the text
   *
   * @return the values, or null if the text is null
   */
  public static List<String> split(String text) {
    if (text == null) {
      return null;
    }
    if (text.isBlank()) {
      return new ArrayList<>();
    }
    return Arrays.stream(text.split("\\|")).map(String::trim).filter(v -> !v.isEmpty())
        .collect(Collectors.toCollection(ArrayList::new));
  }

}
