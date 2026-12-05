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
package org.mybatis.jpetstore.web.interceptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Account;
import org.mybatis.jpetstore.service.AdminService;
import org.mybatis.jpetstore.web.controllers.AccountController.AccountSession;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

@ExtendWith(MockitoExtension.class)
class AdminMenuInterceptorTest {

  @Mock
  private AdminService adminService;

  @InjectMocks
  private AdminMenuInterceptor interceptor;

  @Test
  void checksAdminOncePerMember() {
    when(adminService.isAdmin("j2ee")).thenReturn(true);
    MockHttpSession session = new MockHttpSession();
    session.setAttribute("accountBean", accountSession("j2ee"));

    interceptor.preHandle(request(session), new MockHttpServletResponse(), null);
    interceptor.preHandle(request(session), new MockHttpServletResponse(), null);

    assertThat(session.getAttribute(AdminMenuInterceptor.IS_ADMIN)).isEqualTo(true);
    verify(adminService, times(1)).isAdmin("j2ee");
  }

  @Test
  void checksAgainWhenMemberChanges() {
    when(adminService.isAdmin("j2ee")).thenReturn(true);
    when(adminService.isAdmin("ACID")).thenReturn(false);
    MockHttpSession session = new MockHttpSession();
    session.setAttribute("accountBean", accountSession("j2ee"));
    interceptor.preHandle(request(session), new MockHttpServletResponse(), null);

    session.setAttribute("accountBean", accountSession("ACID"));
    interceptor.preHandle(request(session), new MockHttpServletResponse(), null);

    assertThat(session.getAttribute(AdminMenuInterceptor.IS_ADMIN)).isEqualTo(false);
  }

  @Test
  void removesFlagWhenNotSignedIn() {
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(AdminMenuInterceptor.IS_ADMIN, true);

    interceptor.preHandle(request(session), new MockHttpServletResponse(), null);

    assertThat(session.getAttribute(AdminMenuInterceptor.IS_ADMIN)).isNull();
  }

  private static MockHttpServletRequest request(MockHttpSession session) {
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/catalog");
    request.setSession(session);
    return request;
  }

  private static AccountSession accountSession(String userId) {
    Account account = new Account();
    account.setUsername(userId);
    return new AccountSession(account, List.of(), true);
  }

}
