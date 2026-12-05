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

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.mybatis.jpetstore.service.AdminService;
import org.mybatis.jpetstore.web.controllers.AccountController.AccountSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Allows only admins to access /admin/** (registered in spring-mvc.xml).
 * <p>
 * Not signed in: redirects to the sign in page. Signed in but not an admin: 403.
 */
public class AdminInterceptor implements HandlerInterceptor {

  private final AdminService adminService;

  public AdminInterceptor(AdminService adminService) {
    this.adminService = adminService;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
      throws IOException {
    HttpSession session = request.getSession(false);
    Object accountBean = session == null ? null : session.getAttribute("accountBean");
    if (!(accountBean instanceof AccountSession) || !((AccountSession) accountBean).isAuthenticated()) {
      response.sendRedirect(request.getContextPath() + "/account");
      return false;
    }
    String userId = ((AccountSession) accountBean).getAccount().getUsername();
    if (!adminService.isAdmin(userId)) {
      response.sendError(HttpServletResponse.SC_FORBIDDEN);
      return false;
    }
    return true;
  }

}
