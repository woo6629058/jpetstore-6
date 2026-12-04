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
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/license.css?v=20261204-3" />

<div id="BackLink"><a href="${pageContext.request.contextPath}/license/study?productId=${exam.productId}">학습 및 응시 이력 보기</a></div>
<div class="ClearFloat"></div>
<div id="Catalog" class="License">
    <header class="LicenseHeading"><p class="LicenseEyebrow">PET LICENSE</p><h2><c:out value="${product.name}" /> 시험 결과</h2></header>
    <ol class="LicenseSteps" aria-label="학습 및 시험 순서"><li>1. 사전학습</li><li>2. 시험 응시</li><li aria-current="step">3. 결과 확인</li></ol>
    <c:choose>
        <c:when test="${exam.status != 'DONE'}">
            <div class="LicenseNotice" role="status"><h3 class="SectionTitle">채점 대기 중</h3><p>제출한 답변은 안전하게 저장되어 있습니다. 잠시 후 아래 버튼으로 채점을 다시 요청해 주세요.</p></div>
            <form method="post" action="${pageContext.request.contextPath}/license/exam/regrade">
                <input type="hidden" name="examId" value="${exam.examId}" />
                <input type="hidden" name="licenseToken" value="${licenseToken}" />
                <input class="Button" type="submit" value="채점 다시 요청" />
            </form>
        </c:when>
        <c:otherwise>
            <div class="LicensePanel LicenseResult">
                <h3 class="SectionTitle"><c:out value="${exam.result.label}" /></h3>
                <p class="LicenseScore">${exam.totalScore} / 100점</p><p>합격 기준 ${exam.passScore}점</p>
                <c:choose><c:when test="${exam.result == 'PASS'}"><p>합격 기준을 충족했습니다. 아래에서 분야별 결과와 해설을 확인해 주세요.</p><c:if test="${not empty certificate}"><p><a class="Button" href="${pageContext.request.contextPath}/license/certificate/print?certNo=${certificate.certNo}">인증서 보기</a> <a href="${pageContext.request.contextPath}/account/edit">인증서 목록</a></p></c:if></c:when><c:otherwise><p>아쉬웠던 분야를 다시 학습하고 재응시 가능 일시 이후 도전해 주세요.</p></c:otherwise></c:choose>
            </div>
            <p><button class="Button" type="button" onclick="window.print()">시험 결과 인쇄 / PDF 저장</button></p>
            <c:if test="${exam.result == 'FAIL'}"><p>재응시 가능 일시: <fmt:formatDate value="${exam.retryAvailableAt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul" /></p></c:if>
            <h3 class="SectionTitle">분야별 결과</h3>
            <div class="LicenseTableScroll"><table>
                <tr><th scope="col">분야</th><th scope="col">점수</th><th scope="col">학습 안내</th></tr>
                <c:forEach var="area" items="${scores}"><tr><td><c:out value="${area.key.label}" /></td><td>${area.value} / ${maxima[area.key]}점</td><td><c:choose><c:when test="${weakAreas[area.key]}"><strong>복습이 필요해요</strong> · </c:when><c:otherwise>학습 내용 복습 · </c:otherwise></c:choose><a href="${pageContext.request.contextPath}/license/study?productId=${exam.productId}#study-${area.key}">다시 학습하기</a></td></tr></c:forEach>
            </table></div>
            <h3 class="SectionTitle">문항별 답변과 해설</h3>
            <c:forEach var="question" items="${questions}">
                <c:set var="answer" value="${answers[question.examQuestionId]}" />
                <div class="LicenseTableScroll"><table class="LicenseReview">
                    <tr><th colspan="2">${question.seq}번 · <c:out value="${question.area.label}" /> · ${answer.score} / ${question.points}점 · <c:choose><c:when test="${answer.score == question.points}">정답</c:when><c:when test="${answer.score > 0}">부분 점수</c:when><c:otherwise>오답</c:otherwise></c:choose></th></tr>
                    <tr><td>문제</td><td><c:out value="${question.question}" /></td></tr>
                    <c:if test="${not empty question.options}"><tr><td>선택지</td><td><c:forEach var="option" items="${question.options}" varStatus="s">${s.count}. <c:out value="${option}" /><br /></c:forEach></td></tr></c:if>
                    <tr><td>제출 답변</td><td><c:out value="${answer.userAnswer}" /></td></tr>
                    <tr><td>정답 / 기준 답안</td><td><c:forEach var="accepted" items="${question.answer}"><c:out value="${accepted}" /><br /></c:forEach></td></tr>
                    <c:if test="${question.type == 'ESSAY'}"><tr><td>포함한 개념</td><td><c:forEach var="concept" items="${answer.includedConcepts}"><c:out value="${concept}" /> </c:forEach></td></tr>
                    <tr><td>누락한 개념</td><td><c:forEach var="concept" items="${answer.missingConcepts}"><c:out value="${concept}" /> </c:forEach></td></tr>
                    </c:if><tr><td>피드백</td><td><c:out value="${answer.feedback}" /></td></tr>
                    <tr><td>해설</td><td><c:out value="${question.explanation}" /></td></tr>
                </table></div>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</div>
<div class="PageEnd"></div>
<%@ include file="../common/IncludeBottom.jsp"%>
