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

    <nav class="LicenseBreadcrumb" aria-label="현재 위치">Pet License<span>/</span><a href="${base}?productId=${fn:escapeXml(questionForm.productId)}#question-list">Admin</a><span>/</span><c:choose><c:when test="${question == null}">직접 작성</c:when><c:otherwise>문제 #${question.questionId}</c:otherwise></c:choose></nav>
    <header class="LicenseHeading">
        <c:choose>
            <c:when test="${question == null}"><h2>${fn:escapeXml(questionForm.productId)} 문제 직접 작성</h2></c:when>
            <c:otherwise><h2>문제 #${question.questionId} <span class="AdminBadge ${question.status}">${question.status.label}</span>
                <span class="AdminBadge ${question.sourceType}">${question.sourceType.label}</span></h2></c:otherwise>
        </c:choose>
    </header>

    <c:if test="${not empty message}">
        <div class="LicenseNotice" role="status"><c:out value="${message}" /></div>
    </c:if>
    <c:if test="${not empty errors}">
        <ul class="AdminErrors" role="alert">
            <c:forEach var="error" items="${errors}">
                <li><c:out value="${error}" /></li>
            </c:forEach>
        </ul>
    </c:if>

    <c:if test="${question != null}">
        <dl class="AdminMeta">
            <div><dt>상품 / 분야</dt><dd>${question.productId} · ${question.area.label}</dd></div>
            <div><dt>유형 / 난이도 / 배점</dt><dd>${question.type.label} · ${question.difficulty.label} · ${question.points}점</dd></div>
            <div><dt>생성 일시</dt><dd><fmt:formatDate value="${question.createdAt}" pattern="yyyy-MM-dd HH:mm" /></dd></div>
            <div><dt>검수자 / 검수 일시</dt><dd><c:out value="${empty question.reviewedBy ? '-' : question.reviewedBy}" />
                <fmt:formatDate value="${question.reviewedAt}" pattern="yyyy-MM-dd HH:mm" /></dd></div>
            <c:if test="${question.publishedAt != null}">
                <div><dt>발행 일시</dt><dd><fmt:formatDate value="${question.publishedAt}" pattern="yyyy-MM-dd HH:mm" /></dd></div>
            </c:if>
            <c:if test="${not empty question.rejectReason}">
                <div><dt>반려 사유</dt><dd><c:out value="${question.rejectReason}" /></dd></div>
            </c:if>
        </dl>
    </c:if>

    <c:choose>
        <c:when test="${editable}">
            <c:choose>
                <c:when test="${question == null}"><c:set var="formAction" value="${base}/new" /></c:when>
                <c:otherwise><c:set var="formAction" value="${base}/${question.questionId}" /></c:otherwise>
            </c:choose>
            <form action="${formAction}" method="post">
                <input type="hidden" name="productId" value="${fn:escapeXml(questionForm.productId)}" />
                <table class="AdminForm">
                    <tr>
                        <th>근거 지식</th>
                        <td>
                            <select name="knowledgeId" class="Wide">
                                <c:forEach var="knowledge" items="${knowledgeList}">
                                    <option value="${knowledge.knowledgeId}" ${knowledge.knowledgeId == questionForm.knowledgeId ? 'selected' : ''}>
                                        #${knowledge.knowledgeId} [${knowledge.area.label}] <c:out value="${knowledge.title}" /></option>
                                </c:forEach>
                            </select>
                            <c:if test="${empty knowledgeList}">검증된 지식이 없습니다. 지식을 먼저 등록해 주세요.</c:if>
                        </td>
                    </tr>
                    <tr>
                        <th>유형 / 난이도 / 배점</th>
                        <td>
                            <select name="type">
                                <c:forEach var="type" items="${types}">
                                    <option value="${type}" ${type == questionForm.type ? 'selected' : ''}>${type.label}</option>
                                </c:forEach>
                            </select>
                            <select name="difficulty">
                                <c:forEach var="difficulty" items="${difficulties}">
                                    <option value="${difficulty}" ${difficulty == questionForm.difficulty ? 'selected' : ''}>${difficulty.label}</option>
                                </c:forEach>
                            </select>
                            <input type="number" name="points" min="1" max="100" value="${questionForm.points}" size="4" /> 점
                        </td>
                    </tr>
                    <tr>
                        <th>문제</th>
                        <td><textarea name="question" rows="3"><c:out value="${questionForm.question}" /></textarea></td>
                    </tr>
                    <tr>
                        <th>선택지<span class="AdminHelp">객관식만</span></th>
                        <td class="Options">
                            <input type="text" class="Wide" name="option1" placeholder="1번 보기" value="${fn:escapeXml(questionForm.option1)}" />
                            <input type="text" class="Wide" name="option2" placeholder="2번 보기" value="${fn:escapeXml(questionForm.option2)}" />
                            <input type="text" class="Wide" name="option3" placeholder="3번 보기" value="${fn:escapeXml(questionForm.option3)}" />
                            <input type="text" class="Wide" name="option4" placeholder="4번 보기" value="${fn:escapeXml(questionForm.option4)}" />
                        </td>
                    </tr>
                    <tr>
                        <th>정답</th>
                        <td>
                            <textarea name="answer" rows="2"><c:out value="${questionForm.answer}" /></textarea>
                            <span class="AdminHelp">객관식: 보기 번호(1~4) / OX: O 또는 X / 단답형: 허용 답안을 | 로 구분 / 서술형: 기준 답안</span>
                        </td>
                    </tr>
                    <tr>
                        <th>필수 개념<span class="AdminHelp">서술형만</span></th>
                        <td>
                            <input type="text" class="Wide" name="keyConcepts" value="${fn:escapeXml(questionForm.keyConcepts)}" />
                            <span class="AdminHelp">| 로 구분. 근거 지식의 필수 개념 중에서 고릅니다.</span>
                        </td>
                    </tr>
                    <tr>
                        <th>해설</th>
                        <td><textarea name="explanation" rows="2"><c:out value="${questionForm.explanation}" /></textarea></td>
                    </tr>
                </table>
                <div class="LicenseActions"><input type="submit" value="${question == null ? '검수 대기로 등록' : '수정 저장'}" /></div>
            </form>
        </c:when>
        <c:otherwise>
            <div class="AdminBlock">
                <h4>문제</h4>
                <p class="AdminQuestionText"><c:out value="${question.question}" /></p>
            </div>
            <c:if test="${not empty question.options}">
                <div class="AdminBlock">
                    <h4>선택지</h4>
                    <ol class="AdminOptions">
                        <c:forEach var="option" items="${question.options}" varStatus="s">
                            <li class="${question.answer[0] == s.count ? 'Answer' : ''}">${s.count}. <c:out value="${option}" />
                                <c:if test="${question.answer[0] == s.count}"> (정답)</c:if></li>
                        </c:forEach>
                    </ol>
                </div>
            </c:if>
            <c:if test="${empty question.options}">
                <div class="AdminBlock">
                    <h4>${question.type == 'ESSAY' ? '기준 답안' : '정답'}</h4>
                    <p><c:forEach var="value" items="${question.answer}" varStatus="s"><c:if test="${!s.first}"> | </c:if><c:out value="${value}" /></c:forEach></p>
                </div>
            </c:if>
            <c:if test="${not empty question.keyConcepts}">
                <div class="AdminBlock">
                    <h4>필수 개념</h4>
                    <div class="AdminChips"><c:forEach var="value" items="${question.keyConcepts}"><span><c:out value="${value}" /></span></c:forEach></div>
                </div>
            </c:if>
            <div class="AdminBlock">
                <h4>해설</h4>
                <p><c:out value="${question.explanation}" /></p>
            </div>
        </c:otherwise>
    </c:choose>

    <c:if test="${question != null}">
        <h3 class="SectionTitle">검수</h3>
        <c:choose>
            <c:when test="${question.status == 'DRAFT'}">
                <div class="AdminReview">
                    <form action="${base}/${question.questionId}/publish" method="post">
                        <input type="submit" value="발행" />
                    </form>
                    <form action="${base}/${question.questionId}/reject" method="post">
                        <input type="text" name="rejectReason" size="36" placeholder="반려 사유" />
                        <input type="submit" class="Danger" value="반려" />
                    </form>
                </div>
                <p class="Muted">발행 전에 형식 검증을 다시 확인합니다. 수정한 내용은 먼저 "수정 저장"을 눌러 주세요.</p>
            </c:when>
            <c:when test="${question.status == 'PUBLISHED'}">
                <div class="AdminReview">
                    <form action="${base}/${question.questionId}/retire" method="post">
                        <input type="submit" class="Secondary" value="회수" />
                    </form>
                </div>
                <p class="Muted">발행된 문제는 수정할 수 없습니다. 회수한 뒤 복사본을 만들어 수정해 주세요.</p>
            </c:when>
            <c:otherwise>
                <div class="AdminReview">
                    <form action="${base}/${question.questionId}/copy" method="post">
                        <input type="submit" class="Secondary" value="복사본 만들기" />
                    </form>
                </div>
                <p class="Muted">복사본은 검수 대기 상태로 만들어지며, 수정한 뒤 다시 발행할 수 있습니다.</p>
            </c:otherwise>
        </c:choose>
    </c:if>

    <h3 class="SectionTitle">근거 지식</h3>
    <c:forEach var="knowledge" items="${knowledgeList}">
        <div class="AdminKnowledge">
            <h4>#${knowledge.knowledgeId} <span class="LicenseBadge">${knowledge.area.label}</span> <c:out value="${knowledge.title}" /></h4>
            <p class="LicenseText"><c:out value="${knowledge.content}" /></p>
            <div class="AdminChips"><c:forEach var="value" items="${knowledge.keyConcepts}"><span><c:out value="${value}" /></span></c:forEach></div>
        </div>
    </c:forEach>

    <div class="PageEnd"></div>

</div>

<%@ include file="../common/IncludeBottom.jsp"%>
