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
    <nav class="LicenseBreadcrumb" aria-label="현재 위치">Pet License<span>/</span><a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=${product.categoryId}"><c:out value="${product.categoryId}" /></a><span>/</span><a href="${pageContext.request.contextPath}/license/study?productId=${product.productId}"><c:out value="${product.name}" /></a><span>/</span>시험 결과</nav>
    <div class="LicenseStudyIntro">
    <figure class="LicensePetPortrait">
        <img src="${pageContext.request.contextPath}/images/${studyImage}" alt="<c:out value='${product.name}' /> 상품 이미지" />
    </figure>
    <header class="LicenseHeading">
        <h2><c:out value="${product.name}" /> 시험 결과</h2>
        <p class="LicenseMeta">응시자 <c:out value="${memberName}" /> <span>·</span> 응시일 <fmt:formatDate value="${exam.submittedAt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul" /> <span>·</span> <a href="${pageContext.request.contextPath}/license/study?productId=${product.productId}#exam-guide">응시 이력 보기</a></p>
    </header>
    </div>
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
            <div class="LicensePanel LicenseResult ${exam.result == 'PASS' ? 'Pass' : 'Fail'}">
                <div class="LicenseResultScore">
                    <h3 class="LicenseResultBadge ${exam.result == 'PASS' ? 'Pass' : 'Fail'}"><c:out value="${exam.result.label}" /></h3>
                    <p class="LicenseScore">${exam.totalScore}<small> / 100점</small></p>
                </div>
                <div class="LicenseResultBody">
                    <dl class="LicenseResultFacts">
                        <div><dt>합격 기준</dt><dd>${exam.passScore}점</dd></div>
                        <c:choose>
                            <c:when test="${exam.result == 'PASS'}"><div><dt>결과</dt><dd>기준보다 ${exam.totalScore - exam.passScore}점 높음</dd></div><c:if test="${not empty certificate}"><div><dt>인증 번호</dt><dd><c:out value="${certificate.certNo}" /></dd></div></c:if></c:when>
                            <c:otherwise><div><dt>합격까지</dt><dd>${exam.passScore - exam.totalScore}점 부족</dd></div>
                                <div><dt>재응시 가능</dt><dd><fmt:formatDate value="${exam.retryAvailableAt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul" /></dd></div></c:otherwise>
                        </c:choose>
                    </dl>
                    <p class="LicenseResultMessage"><c:choose><c:when test="${exam.result == 'PASS'}">합격을 축하해요! 인증서가 발급되어 이제 이 동물을 구매할 수 있어요.</c:when><c:otherwise>아래 분야별 결과에서 점수가 낮은 분야를 다시 학습한 뒤 재응시해 주세요.</c:otherwise></c:choose></p>
                    <div class="LicenseResultActions">
                        <c:if test="${exam.result == 'PASS' and not empty certificate}"><a class="Button" href="${pageContext.request.contextPath}/license/certificate/print?certNo=${certificate.certNo}">인증서 보기</a>
                        <a class="Button Secondary" href="${pageContext.request.contextPath}/license/certificates">My Licenses</a></c:if>
                        <c:if test="${exam.result == 'FAIL'}"><a class="Button" href="${pageContext.request.contextPath}/license/study?productId=${exam.productId}">다시 학습하기</a></c:if>
                        <button class="Button Secondary" type="button" onclick="window.print()">학습 결과 PDF</button>
                    </div>
                </div>
            </div>
            <h3 class="SectionTitle">분야별 결과</h3>
            <div class="LicenseTableScroll"><table>
                <tr><th scope="col">분야</th><th scope="col">점수</th><th scope="col">학습 안내</th></tr>
                <c:forEach var="area" items="${scores}"><tr><td><c:out value="${area.key.label}" /></td><td>${area.value} / ${maxima[area.key]}점</td><td><c:choose><c:when test="${weakAreas[area.key]}"><strong>복습 필요</strong> · </c:when><c:otherwise>학습 내용 복습 · </c:otherwise></c:choose><a href="${pageContext.request.contextPath}/license/study?productId=${exam.productId}#study-${area.key}">다시 학습하기</a></td></tr></c:forEach>
            </table></div>
            <h3 class="SectionTitle">문항별 답변과 해설</h3>
            <c:forEach var="question" items="${questions}">
                <c:set var="answer" value="${answers[question.examQuestionId]}" />
                <div class="LicenseTableScroll"><table class="LicenseReview">
                    <tr><th colspan="2">${question.seq}번 · <c:out value="${question.area.label}" /> · ${answer.score} / ${question.points}점 · <c:choose><c:when test="${answer.score == question.points}">정답</c:when><c:when test="${answer.score > 0}">부분 점수</c:when><c:otherwise>오답</c:otherwise></c:choose></th></tr>
                    <tr><td>문제</td><td><c:out value="${question.question}" /></td></tr>
                    <c:if test="${not empty question.options}"><tr><td>선택지</td><td><c:forEach var="option" items="${question.options}" varStatus="s">${s.count}. <c:out value="${option}" /><br /></c:forEach></td></tr></c:if>
                    <tr><td>제출 답변</td><td><c:choose><c:when test="${question.type == 'MULTIPLE_CHOICE' and not empty answer.userAnswer}">${answer.userAnswer}. <c:out value="${question.options[answer.userAnswer - 1]}" /></c:when><c:otherwise><c:out value="${answer.userAnswer}" /></c:otherwise></c:choose></td></tr>
                    <tr><td>정답 / 기준 답안</td><td><c:forEach var="accepted" items="${question.answer}"><c:choose><c:when test="${question.type == 'MULTIPLE_CHOICE'}">${accepted}. <c:out value="${question.options[accepted - 1]}" /></c:when><c:otherwise><c:out value="${accepted}" /></c:otherwise></c:choose><br /></c:forEach></td></tr>
                    <c:if test="${question.type == 'ESSAY'}"><tr><td>포함한 개념</td><td><c:forEach var="concept" items="${answer.includedConcepts}"><c:out value="${concept}" /> </c:forEach></td></tr>
                    <tr><td>누락한 개념</td><td><c:forEach var="concept" items="${answer.missingConcepts}"><c:out value="${concept}" /> </c:forEach></td></tr>
                    </c:if><c:if test="${not empty answer.feedback and answer.feedback != question.explanation and answer.feedback != '정답입니다.'}"><tr><td>피드백</td><td><c:out value="${answer.feedback}" /></td></tr></c:if>
                    <tr><td>해설</td><td><c:out value="${question.explanation}" /></td></tr>
                </table></div>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</div>
<div class="PageEnd"></div>
<script>document.title = "PetLicense_Result_${exam.productId}_${exam.examId}";</script>
<%@ include file="../common/IncludeBottom.jsp"%>
