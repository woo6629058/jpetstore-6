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

import org.mybatis.jpetstore.mapper.AdminMapper;
import org.springframework.stereotype.Service;

/**
 * Checks whether a member is an admin (pet_admin).
 */
@Service
public class AdminService {

  private final AdminMapper adminMapper;

  public AdminService(AdminMapper adminMapper) {
    this.adminMapper = adminMapper;
  }

  /**
   * Checks whether the member is an admin.
   *
   * @param userId
   *          the user id
   *
   * @return true if the member is registered in pet_admin
   */
  public boolean isAdmin(String userId) {
    return userId != null && adminMapper.countAdmin(userId) > 0;
  }

}
