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

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.mybatis.jpetstore.service.AdminService;
import org.mybatis.jpetstore.web.controllers.AccountController.AccountSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Stores whether the signed-in member is an admin in the session ("isAdmin"), so that JSP can show the admin menu.
 * <p>
 * The check runs once per member: the checked user id is kept in "adminCheckedUser".
 */
public class AdminMenuInterceptor implements HandlerInterceptor {

  /** Session attribute: true if the signed-in member is an admin. */
  public static final String IS_ADMIN = "isAdmin";
  private static final String CHECKED_USER = "adminCheckedUser";

  private final AdminService adminService;

  public AdminMenuInterceptor(AdminService adminService) {
    this.adminService = adminService;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    HttpSession session = request.getSession(false);
    if (session == null) {
      return true;
    }
    Object accountBean = session.getAttribute("accountBean");
    if (!(accountBean instanceof AccountSession) || !((AccountSession) accountBean).isAuthenticated()) {
      session.removeAttribute(IS_ADMIN);
      session.removeAttribute(CHECKED_USER);
      return true;
    }
    String userId = ((AccountSession) accountBean).getAccount().getUsername();
    if (!userId.equals(session.getAttribute(CHECKED_USER))) {
      session.setAttribute(IS_ADMIN, adminService.isAdmin(userId));
      session.setAttribute(CHECKED_USER, userId);
    }
    return true;
  }

}
