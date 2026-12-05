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
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/license.css?v=20261205-5" />

<div id="Catalog" class="License LicenseStudy">
    <nav class="LicenseBreadcrumb" aria-label="현재 위치">Pet License<span>/</span><a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=${product.categoryId}"><c:out value="${product.categoryId}" /></a><span>/</span><c:out value="${product.name}" /></nav>
    <div class="LicenseStudyIntro">
    <figure class="LicensePetPortrait">
        <img src="${pageContext.request.contextPath}/images/${studyImage}" alt="<c:out value='${product.name}' /> 상품 이미지" />
    </figure>
    <header class="LicenseHeading">
        <h2><c:out value="${product.name}" /> 사전학습</h2>
        <p class="LicenseLead">학습을 마치고 시험에 합격하면 입양할 수 있어요.</p>
        <p class="LicenseMeta"><c:out value="${policy.riskLevel.label}" /> <span>·</span> 합격 기준 ${policy.passScore}점 <span>·</span> <c:choose><c:when test="${not empty certificate}">인증 완료</c:when><c:when test="${not studyReady}">자료 준비 중</c:when><c:when test="${not empty studyLog}">학습 완료</c:when><c:otherwise>학습 전</c:otherwise></c:choose></p>
    </header>
    </div>
    <c:if test="${not empty preparationIssue}"><div class="LicenseNotice" role="status"><strong>아직 준비 중이에요</strong><p class="LicenseText"><c:out value="${preparationIssue}" /></p></div></c:if>
    <c:if test="${policy.riskLevel == 'HIGH_RISK'}"><div class="LicenseNotice"><strong>입양 전에 꼭 확인해 주세요</strong><p>가정 사육의 어려움과 필요한 전문 시설을 먼저 확인해 주세요. 책임구매 서술형 문제가 포함됩니다.</p></div></c:if>
    <nav class="LicenseNav LicenseStudyNav" aria-label="학습 분야">
        <c:forEach var="area" items="${knowledgeByArea}"><a href="#study-${area.key}"><c:out value="${area.key.label}" /><c:if test="${empty area.value}"><span class="LicenseNavNote">준비 중</span></c:if></a></c:forEach>
        <a href="#exam-guide">시험 안내</a>
    </nav>
    <c:forEach var="area" items="${knowledgeByArea}" varStatus="areaStatus">
        <section id="study-${area.key}" class="LicenseArea" aria-labelledby="title-${area.key}">
            <h3 class="SectionTitle" id="title-${area.key}"><c:out value="${area.key.label}" /></h3>
            <c:if test="${empty area.value}"><p class="LicenseEmpty">이 분야의 검증된 학습 자료를 준비하고 있습니다.</p></c:if>
            <c:forEach var="knowledge" items="${area.value}" varStatus="knowledgeStatus">
                <article class="LicensePanel LicenseKnowledge">
                    <div class="LicenseKnowledgeBody">
                    <h4><c:out value="${knowledge.title}" /> <c:if test="${knowledge.importance == 'HIGH'}"><span class="LicenseBadge">중요</span></c:if></h4>
                    <p class="LicenseText"><c:out value="${knowledge.content}" /></p>
                    <c:if test="${not empty knowledge.keyConcepts}"><p>핵심 개념: <c:forEach var="concept" items="${knowledge.keyConcepts}" varStatus="s"><c:if test="${not s.first}"> · </c:if><c:out value="${concept}" /></c:forEach></p></c:if>
                    <p class="LicenseSource">출처: <c:forEach var="link" items="${knowledge.sourceLinks}" varStatus="ls"><c:if test="${not ls.first}"> · </c:if><c:choose><c:when test="${not empty link.url}"><a href="<c:out value="${link.url}" />" target="_blank" rel="noopener noreferrer"><c:out value="${link.label}" /></a></c:when><c:otherwise><c:out value="${link.label}" /></c:otherwise></c:choose></c:forEach></p>
                    </div>
                </article>
            </c:forEach>
        </section>
    </c:forEach>
    <section id="exam-guide" class="LicenseArea" aria-labelledby="exam-guide-title">
        <h3 class="SectionTitle" id="exam-guide-title">시험 보기</h3>
        <p class="LicenseExamSummary">총 100점 <span>·</span> 합격 ${policy.passScore}점 <span>·</span> 불합격 후 ${retryDays}일 뒤 재응시</p>
        <details class="LicenseGuide"><summary>응시 전에 읽어 주세요</summary>
            <ul class="LicenseList">
                <li>네 분야의 학습을 완료한 뒤 시험에 응시할 수 있습니다.</li>
                <li>총점은 100점이며 이번 상품의 합격 기준은 ${policy.passScore}점입니다.</li>
                <li>책임구매 문제는 일반 2개, 주의 3개, 고위험 4개가 출제됩니다. 다른 분야는 각 최대 2개입니다.</li>
                <li>객관식·OX·단답형·서술형 중 발행된 문제로 구성됩니다. 모든 문제에 답변해 주세요.</li>
                <li>제출 후 답변은 수정할 수 없습니다. 불합격 시 제출 시점부터 ${retryDays}일 후 재응시할 수 있습니다.</li>
            </ul>
        </details>
        <div class="LicenseActions FormActions">
            <c:choose>
                <c:when test="${not empty activeExam}"><p><a class="Button" href="${pageContext.request.contextPath}/license/exam?examId=${activeExam.examId}"><c:choose><c:when test="${activeExam.status == 'READY'}">진행 중인 시험 이어가기</c:when><c:otherwise>제출한 시험 결과 확인</c:otherwise></c:choose></a></p></c:when>
                <c:when test="${not empty certificate}"><div class="LicenseNotice LicenseDone">
                    <strong>합격했어요</strong>
                    <p>인증서가 발급되어 이제 <c:out value="${product.name}" />을(를) 구매할 수 있어요.</p>
                    <div class="LicenseResultActions">
                        <a class="Button" href="${pageContext.request.contextPath}/catalog/viewProduct?productId=${product.productId}">구매하러 가기</a>
                        <a class="Button Secondary" href="${pageContext.request.contextPath}/license/certificate/print?certNo=${certificate.certNo}">인증서 보기</a>
                    </div>
                </div></c:when>
                <c:when test="${not empty blockReason}"><div class="LicenseNotice"><strong>지금은 응시할 수 없어요</strong><p><c:out value="${blockReason}" /></p></div></c:when>
                <c:when test="${not studyReady}"><p>학습 자료가 모두 준비되면 학습 완료와 시험 응시가 열립니다.</p></c:when>
                <c:when test="${empty studyLog}">
                    <form method="post" action="${pageContext.request.contextPath}/license/study/complete">
                        <input type="hidden" name="productId" value="<c:out value='${product.productId}' />" />
                        <input type="hidden" name="licenseToken" value="${licenseToken}" />
                        <p><label><input type="checkbox" required="required" /> 학습 내용과 응시 방법을 확인했습니다.</label></p>
                        <input class="Button" type="submit" value="학습 완료" />
                    </form>
                </c:when>
                <c:when test="${not empty preparationIssue}"><p>학습은 완료되었습니다. 시험 문제가 준비되면 응시할 수 있습니다.</p></c:when>
                <c:otherwise>
                    <p>학습을 마쳤어요. 준비되면 시험을 시작해 주세요.</p>
                    <form method="post" action="${pageContext.request.contextPath}/license/exam/start">
                        <input type="hidden" name="productId" value="<c:out value='${product.productId}' />" />
                        <input type="hidden" name="licenseToken" value="${licenseToken}" />
                        <input class="Button" type="submit" value="시험 시작" />
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
    <c:if test="${empty certificate}"><p class="LicenseReturn"><a href="${pageContext.request.contextPath}/catalog/viewProduct?productId=${product.productId}">상품으로 돌아가기</a></p></c:if>
    <h3 class="SectionTitle">응시 이력</h3>
    <c:choose><c:when test="${empty history}"><p class="LicenseEmpty">아직 응시한 시험이 없습니다.</p></c:when><c:otherwise>
        <div class="LicenseTableScroll"><table>
            <caption>전체 ${history.size()}회 응시</caption>
            <tr><th scope="col">응시 일시</th><th scope="col">상태</th><th scope="col">점수</th><th scope="col"></th></tr>
            <c:forEach var="previous" items="${history}"><tr><td><fmt:formatDate value="${previous.startedAt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul" /></td><td><c:out value="${previous.status.label}" /></td><td><c:choose><c:when test="${previous.status == 'DONE'}">${previous.totalScore} / 100점</c:when><c:otherwise>미확정</c:otherwise></c:choose></td><td class="LicenseCertActions"><c:choose><c:when test="${previous.status == 'READY'}"><a class="Button Secondary" href="${pageContext.request.contextPath}/license/exam?examId=${previous.examId}">이어서 응시</a></c:when><c:otherwise><a class="Button Secondary" href="${pageContext.request.contextPath}/license/result?examId=${previous.examId}">결과 보기</a></c:otherwise></c:choose></td></tr></c:forEach>
        </table></div>
    </c:otherwise></c:choose>
</div>
<script src="${pageContext.request.contextPath}/js/license-study.js?v=20261201-5" defer="defer"></script>
<div class="PageEnd"></div>
<%@ include file="../common/IncludeBottom.jsp"%>
