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
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/license.css?v=20261205-6" />

<div id="Catalog" class="License">
    <nav class="LicenseBreadcrumb" aria-label="현재 위치">Pet License<span>/</span><a href="${pageContext.request.contextPath}/license/certificates">My Licenses</a><span>/</span>진위 조회</nav>
    <header class="LicenseHeading"><h2>인증서 진위 조회</h2></header>
    <c:choose>
        <c:when test="${empty certificate}">
    <div class="LicenseVerifyResult Invalid">
        <span class="LicenseResultBadge Fail">유효하지 않음</span>
        <p>인증 번호 <strong><c:out value="${certNo}" /></strong>에 해당하는 인증서가 없습니다. 번호를 다시 확인해 주세요.</p>
    </div>
        </c:when>
        <c:otherwise>
    <div class="LicenseVerifyResult">
        <span class="LicenseResultBadge Pass">유효한 인증서</span>
        <p>JPetStore에서 발급한 입양 준비 인증서입니다.</p>
    </div>
    <div class="LicenseTableScroll"><table class="LicenseVerifyTable">
        <tr><td>인증 번호</td><td><c:out value="${certificate.certNo}" /></td></tr>
        <tr><td>인증 동물</td><td><c:out value="${product.name}" /> (<c:out value="${certificate.productId}" />)</td></tr>
        <tr><td>인증자</td><td><c:out value="${holderName}" /></td></tr>
        <tr><td>시험 점수</td><td>${certificate.score}점 (합격 기준 ${exam.passScore}점)</td></tr>
        <tr><td>합격일</td><td><fmt:formatDate value="${certificate.issuedAt}" pattern="yyyy-MM-dd" timeZone="Asia/Seoul" /></td></tr>
    </table></div>
        </c:otherwise>
    </c:choose>
</div>
<div class="PageEnd"></div>
<%@ include file="../common/IncludeBottom.jsp"%>
