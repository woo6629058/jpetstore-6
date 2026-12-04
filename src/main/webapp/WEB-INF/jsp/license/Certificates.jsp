<%--

       Copyright 2010-2026 the original author or authors.

       Licensed under the Apache License, Version 2.0 (the "License");
       you may not use this file except in compliance with the License.
       You may obtain a copy of the License at

          https://www.apache.org/licenses/LICENSE-2.0

       Unless required by applicable law or agreed to in writing, software
       distributed under the License is distributed on an "AS IS" BASIS,
       WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
       See the License for the specific language governing permissions and
       limitations under the License.

--%>
<%@ page pageEncoding="UTF-8"%>
<%@ include file="../common/IncludeTop.jsp"%>
<div id="BackLink"><a href="${pageContext.request.contextPath}/catalog">쇼핑몰로 돌아가기</a></div><div class="ClearFloat"></div>
<div id="Catalog" class="License"><h2>입양 준비 인증서</h2>
  <c:choose><c:when test="${empty certificates}"><p>발급된 인증서가 없습니다. 동물 학습과 시험을 완료해 주세요.</p></c:when><c:otherwise>
    <div class="LicenseTableScroll"><table><tr><th>인증 번호</th><th>동물 상품</th><th>점수</th><th>발급 일시</th><th>문서</th></tr>
      <c:forEach var="certificate" items="${certificates}"><tr><td><c:out value="${certificate.certNo}" /></td><td><c:out value="${certificateProducts[certificate.productId].name}" /> (<c:out value="${certificate.productId}" />)</td><td>${certificate.score}점</td><td><fmt:formatDate value="${certificate.issuedAt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul" /></td><td><a class="Button" href="${pageContext.request.contextPath}/license/certificate/print?certNo=${certificate.certNo}">인증서 보기</a> · <a href="${pageContext.request.contextPath}/license/certificate?certNo=${certificate.certNo}">진위 확인</a></td></tr></c:forEach>
    </table></div>
  </c:otherwise></c:choose>
  <h3 class="SectionTitle">인증서 진위 조회</h3><form method="get" action="${pageContext.request.contextPath}/license/certificate"><label>인증 번호 <input name="certNo" maxlength="16" required="required" /></label> <input class="Button" type="submit" value="조회" /></form>
</div><div class="PageEnd"></div><%@ include file="../common/IncludeBottom.jsp"%>
