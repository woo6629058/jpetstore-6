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
<%@ include file="../common/IncludeTop.jsp"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/license.css?v=20261205-4" />
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css?v=20261205-2" />

<div id="Catalog" class="License Admin">

    <nav class="LicenseBreadcrumb" aria-label="현재 위치">Pet License<span>/</span>Admin</nav>
    <header class="LicenseHeading">
        <h2>문제 은행</h2>
        <p class="LicenseLead">AI 초안을 검수해 발행하고, 상품별로 시험을 낼 수 있는지 확인합니다.</p>
    </header>
    <nav class="LicenseNav LicenseStudyNav AdminNav" aria-label="문제 은행 메뉴">
        <a href="#coverage">상품별 발행 현황</a>
        <a href="#question-list">문제 목록</a>
    </nav>

    <h3 class="SectionTitle" id="coverage">상품별 발행 현황</h3>
    <p class="Muted">실제 시험 출제 규칙(분야별 문항 수, 위험도별 책임구매 문항, 서술형 수)으로 확인합니다.</p>
    <div class="LicenseTableScroll">
    <table>
        <tr>
            <th>상품</th>
            <th class="Num">발행 문제</th>
            <c:forEach var="area" items="${areas}">
                <th class="Num">${area.label}</th>
            </c:forEach>
            <th class="Num">배점 합계</th>
            <th>상태</th>
        </tr>
        <c:forEach var="coverage" items="${coverageList}">
            <tr>
                <td class="ProductCell"><a href="${pageContext.request.contextPath}/admin/questions?productId=${coverage.productId}#question-list">${coverage.productId}</a>
                    <div class="Muted"><c:out value="${coverage.productName}" /></div></td>
                <td class="Num">${coverage.questionCount}개</td>
                <c:forEach var="area" items="${areas}">
                    <td class="Num">${coverage.areaPoints[area]}점</td>
                </c:forEach>
                <td class="Num">${coverage.totalPoints}점</td>
                <td>
                    <c:choose>
                        <c:when test="${coverage.ready}"><span class="AdminBadge Ready">출제 가능</span></c:when>
                        <c:otherwise><span class="AdminBadge Blocked">출제 불가</span>
                            <div class="Muted PrepIssue"><c:out value="${coverage.preparationIssue}" /></div></c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
    </table>
    </div>

    <h3 class="SectionTitle" id="question-list">문제 목록</h3>
    <form class="AdminFilter" action="${pageContext.request.contextPath}/admin/questions#question-list" method="get">
        <label>상품
            <select name="productId">
                <option value="">전체</option>
                <c:forEach var="coverage" items="${coverageList}">
                    <option value="${coverage.productId}" ${coverage.productId == param.productId ? 'selected' : ''}>
                        ${coverage.productId} <c:out value="${coverage.productName}" /></option>
                </c:forEach>
            </select>
        </label>
        <label>분야
            <select name="area">
                <option value="">전체</option>
                <c:forEach var="area" items="${areas}">
                    <option value="${area}" ${area.name() == param.area ? 'selected' : ''}>${area.label}</option>
                </c:forEach>
            </select>
        </label>
        <label>유형
            <select name="type">
                <option value="">전체</option>
                <c:forEach var="type" items="${types}">
                    <option value="${type}" ${type.name() == param.type ? 'selected' : ''}>${type.label}</option>
                </c:forEach>
            </select>
        </label>
        <label>상태
            <select name="status">
                <option value="">전체</option>
                <c:forEach var="status" items="${statuses}">
                    <option value="${status}" ${status.name() == param.status ? 'selected' : ''}>${status.label}</option>
                </c:forEach>
            </select>
        </label>
        <input type="submit" value="조회" />
    </form>

    <c:if test="${not empty param.productId}">
        <div class="AdminToolbar">
            <strong>${fn:escapeXml(param.productId)} 문제 추가</strong>
            <a class="Button" href="${pageContext.request.contextPath}/admin/questions/generate?productId=${fn:escapeXml(param.productId)}">AI 초안 생성</a>
            <a class="Button Secondary" href="${pageContext.request.contextPath}/admin/questions/new?productId=${fn:escapeXml(param.productId)}">직접 작성</a>
        </div>
    </c:if>

    <div class="LicenseTableScroll">
    <table>
        <tr>
            <th>ID</th>
            <th>상품</th>
            <th>분야</th>
            <th>유형</th>
            <th>난이도</th>
            <th class="Num">배점</th>
            <th>문제</th>
            <th>상태</th>
            <th>생성</th>
        </tr>
        <c:forEach var="question" items="${questionList}">
            <tr>
                <td class="NoWrap"><a href="${pageContext.request.contextPath}/admin/questions/${question.questionId}">#${question.questionId}</a></td>
                <td class="NoWrap">${question.productId}</td>
                <td class="NoWrap">${question.area.label}</td>
                <td class="NoWrap">${question.type.label}</td>
                <td class="NoWrap">${question.difficulty.label}</td>
                <td class="Num">${question.points}</td>
                <td>
                    <a href="${pageContext.request.contextPath}/admin/questions/${question.questionId}">
                        <c:out value="${fn:length(question.question) > 60 ? fn:substring(question.question, 0, 60).concat('...') : question.question}" /></a>
                </td>
                <td><span class="AdminBadge ${question.status}">${question.status.label}</span></td>
                <td class="NoWrap"><span class="AdminBadge ${question.sourceType}">${question.sourceType.label}</span>
                    <div class="Muted"><fmt:formatDate value="${question.createdAt}" pattern="yyyy-MM-dd HH:mm" /></div></td>
            </tr>
        </c:forEach>
        <c:if test="${empty questionList}">
            <tr>
                <td colspan="9" class="LicenseEmpty">조건에 맞는 문제가 없습니다.</td>
            </tr>
        </c:if>
    </table>
    </div>

    <div class="PageEnd"></div>

</div>

<%@ include file="../common/IncludeBottom.jsp"%>
