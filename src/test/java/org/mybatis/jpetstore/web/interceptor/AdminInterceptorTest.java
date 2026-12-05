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

@ExtendWith(MockitoExtension.class)
class AdminInterceptorTest {

  @Mock
  private AdminService adminService;

  @InjectMocks
  private AdminInterceptor interceptor;

  @Test
  void redirectsWhenNotSignedIn() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/jpetstore/admin/questions");
    request.setContextPath("/jpetstore");
    MockHttpServletResponse response = new MockHttpServletResponse();

    assertThat(interceptor.preHandle(request, response, null)).isFalse();
    assertThat(response.getRedirectedUrl()).isEqualTo("/jpetstore/account");
  }

  @Test
  void forbidsMemberWhoIsNotAdmin() throws Exception {
    when(adminService.isAdmin("ACID")).thenReturn(false);
    MockHttpServletRequest request = signedInRequest("ACID");
    MockHttpServletResponse response = new MockHttpServletResponse();

    assertThat(interceptor.preHandle(request, response, null)).isFalse();
    assertThat(response.getStatus()).isEqualTo(403);
  }

  @Test
  void allowsAdmin() throws Exception {
    when(adminService.isAdmin("j2ee")).thenReturn(true);

    assertThat(interceptor.preHandle(signedInRequest("j2ee"), new MockHttpServletResponse(), null)).isTrue();
  }

  private static MockHttpServletRequest signedInRequest(String userId) {
    Account account = new Account();
    account.setUsername(userId);
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin/questions");
    request.getSession().setAttribute("accountBean", new AccountSession(account, List.of(), true));
    return request;
  }

}
