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
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/license.css?v=20261205-6" />
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css?v=20261205-2" />

<c:set var="base" value="${pageContext.request.contextPath}/admin/questions" />


<div id="Catalog" class="License Admin">

    <nav class="LicenseBreadcrumb" aria-label="현재 위치">Pet License<span>/</span><a href="${base}?productId=${fn:escapeXml(productId)}#question-list">Admin</a><span>/</span>AI 초안 생성</nav>
    <header class="LicenseHeading">
        <h2>${fn:escapeXml(productId)} AI 초안 생성</h2>
        <p class="LicenseLead">선택한 검증 지식과 상품 정보만 AI에 전달합니다. 형식 검증을 통과한 문제만 검수 대기로 저장되며, 검수 후 발행해야 시험에 출제됩니다.</p>
    </header>

    <form action="${base}/generate" method="post">
        <input type="hidden" name="productId" value="${fn:escapeXml(productId)}" />
        <table class="AdminForm">
            <tr>
                <th>근거 지식</th>
                <td>
                    <select name="knowledgeId" class="Wide">
                        <c:forEach var="knowledge" items="${knowledgeList}">
                            <option value="${knowledge.knowledgeId}" ${knowledge.knowledgeId == knowledgeId ? 'selected' : ''}>
                                #${knowledge.knowledgeId} [${knowledge.area.label}] <c:out value="${knowledge.title}" /></option>
                        </c:forEach>
                    </select>
                    <c:if test="${empty knowledgeList}">검증된 지식이 없습니다. 지식을 먼저 등록해 주세요.</c:if>
                </td>
            </tr>
            <tr>
                <th>유형 / 난이도</th>
                <td>
                    <select name="type">
                        <c:forEach var="option" items="${types}">
                            <option value="${option}" ${option == type ? 'selected' : ''}>${option.label}</option>
                        </c:forEach>
                    </select>
                    <select name="difficulty">
                        <c:forEach var="option" items="${difficulties}">
                            <option value="${option}" ${option == difficulty ? 'selected' : ''}>${option.label}</option>
                        </c:forEach>
                    </select>
                </td>
            </tr>
            <tr>
                <th>배점 / 개수</th>
                <td>
                    <input type="number" name="points" min="1" max="100" value="${points}" size="4" /> 점
                    <input type="number" name="count" min="1" max="${maxCount}" value="${count}" size="4" /> 개
                    <span class="AdminHelp">한 번에 최대 ${maxCount}개까지 만들 수 있습니다.</span>
                </td>
            </tr>
        </table>
        <div class="LicenseActions"><input type="submit" value="AI 초안 생성" /></div>
    </form>

    <c:if test="${result != null}">
        <h3 class="SectionTitle">생성 결과</h3>
        <c:choose>
            <c:when test="${result.failed}">
                <ul class="AdminErrors" role="alert"><li><c:out value="${result.error}" /></li></ul>
            </c:when>
            <c:otherwise>
                <p class="LicenseExamSummary">저장 ${fn:length(result.savedQuestions)}개 <span>·</span> 검증 실패 ${fn:length(result.rejectedDrafts)}개</p>
                <c:if test="${not empty result.savedQuestions}">
                    <div class="LicenseTableScroll">
                    <table>
                        <tr><th>ID</th><th>유형</th><th class="Num">배점</th><th>문제 (검수 대기)</th></tr>
                        <c:forEach var="question" items="${result.savedQuestions}">
                            <tr>
                                <td class="NoWrap"><a href="${base}/${question.questionId}">#${question.questionId}</a></td>
                                <td class="NoWrap">${question.type.label}</td>
                                <td class="Num">${question.points}</td>
                                <td><a href="${base}/${question.questionId}"><c:out value="${question.question}" /></a></td>
                            </tr>
                        </c:forEach>
                    </table>
                    </div>
                    <div class="AdminToolbar"><a class="Button" href="${base}?productId=${fn:escapeXml(productId)}&amp;status=DRAFT#question-list">검수 대기 문제 보러 가기</a></div>
                </c:if>
                <c:if test="${not empty result.rejectedDrafts}">
                    <h3 class="SectionTitle">검증 실패 (저장되지 않음)</h3>
                    <div class="LicenseTableScroll">
                    <table>
                        <tr><th>문제</th><th>실패 이유</th></tr>
                        <c:forEach var="rejected" items="${result.rejectedDrafts}">
                            <tr>
                                <td><c:out value="${rejected.question.question}" /></td>
                                <td style="color: #9b2c1f;">
                                    <c:forEach var="error" items="${rejected.errors}"><c:out value="${error}" /><br /></c:forEach>
                                </td>
                            </tr>
                        </c:forEach>
                    </table>
                    </div>
                    <p class="Muted">조건을 바꾸거나 다시 생성해 주세요.</p>
                </c:if>
            </c:otherwise>
        </c:choose>
    </c:if>

    <div class="PageEnd"></div>

</div>

<%@ include file="../common/IncludeBottom.jsp"%>
