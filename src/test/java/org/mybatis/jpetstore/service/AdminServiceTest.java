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
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.mapper.AdminMapper;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

  @Mock
  private AdminMapper adminMapper;

  @InjectMocks
  private AdminService adminService;

  @Test
  void isAdmin() {
    when(adminMapper.countAdmin("j2ee")).thenReturn(1);
    when(adminMapper.countAdmin("ACID")).thenReturn(0);

    assertThat(adminService.isAdmin("j2ee")).isTrue();
    assertThat(adminService.isAdmin("ACID")).isFalse();
    assertThat(adminService.isAdmin(null)).isFalse();
  }

}
