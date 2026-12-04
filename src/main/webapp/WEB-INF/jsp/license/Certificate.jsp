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
<div id="BackLink"><a href="${pageContext.request.contextPath}/license/certificates">인증서 목록</a></div><div class="ClearFloat"></div>
<div id="Catalog" class="License"><h2>인증서 진위 조회 결과</h2><div class="LicensePanel">
  <h3 class="SectionTitle">유효한 입양 준비 인증서입니다</h3><p>인증 번호: <strong><c:out value="${certificate.certNo}" /></strong></p><p>인증 대상 동물: <c:out value="${product.name}" /> (<c:out value="${certificate.productId}" />)</p><p>인증자(아이디): <c:out value="${certificate.userId}" /></p><p>합격 점수: ${certificate.score}점</p><p>인증 날짜: <fmt:formatDate value="${certificate.issuedAt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul" /></p><p>인증 기관: jpetstore</p>
</div></div><div class="PageEnd"></div><%@ include file="../common/IncludeBottom.jsp"%>
