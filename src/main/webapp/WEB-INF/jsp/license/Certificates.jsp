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
        <nav class="LicenseBreadcrumb" aria-label="현재 위치">Pet License<span>/</span>My Licenses</nav>
    <header class="LicenseHeading"><h2>My Licenses</h2><p class="LicenseLead">발급받은 인증서와 시험 결과를 한곳에서 확인할 수 있어요.</p></header>
    <h3 class="SectionTitle">입양 준비 인증서</h3>
    <c:choose>
        <c:when test="${empty certificates}"><p class="LicenseEmpty">발급된 인증서가 없습니다. 동물 사전학습과 시험을 마치면 여기에 추가돼요.</p></c:when>
        <c:otherwise>
            <div class="LicenseTableScroll"><table class="LicenseCertTable">
                <tr><th scope="col">동물</th><th scope="col">점수</th><th scope="col">합격일</th><th scope="col">인증 번호</th><th scope="col"></th></tr>
                <c:forEach var="certificate" items="${certificates}"><tr>
                    <td><c:out value="${certificateProducts[certificate.productId].name}" /> <span class="LicenseSource"><c:out value="${certificate.productId}" /></span></td>
                    <td>${certificate.score}점</td>
                    <td><fmt:formatDate value="${certificate.issuedAt}" pattern="yyyy-MM-dd" timeZone="Asia/Seoul" /></td>
                    <td><c:out value="${certificate.certNo}" /></td>
                    <td class="LicenseCertActions"><a class="Button" href="${pageContext.request.contextPath}/license/certificate/print?certNo=${certificate.certNo}">인증서 보기</a></td>
                </tr></c:forEach>
            </table></div>
        </c:otherwise>
    </c:choose>
    <h3 class="SectionTitle">응시 이력</h3>
    <c:choose>
        <c:when test="${empty exams}"><p class="LicenseEmpty">아직 응시한 시험이 없습니다.</p></c:when>
        <c:otherwise>
            <div class="LicenseTableScroll"><table class="LicenseCertTable">
                <caption>전체 ${exams.size()}회 응시</caption>
                <tr><th scope="col">동물</th><th scope="col">점수</th><th scope="col">응시일</th><th scope="col">결과</th><th scope="col"></th></tr>
                <c:forEach var="exam" items="${exams}"><tr>
                    <td><c:out value="${certificateProducts[exam.productId].name}" /> <span class="LicenseSource"><c:out value="${exam.productId}" /></span></td>
                    <td><c:choose><c:when test="${exam.status == 'DONE'}">${exam.totalScore}점</c:when><c:otherwise>-</c:otherwise></c:choose></td>
                    <td><fmt:formatDate value="${exam.startedAt}" pattern="yyyy-MM-dd" timeZone="Asia/Seoul" /></td>
                    <td><c:choose>
                        <c:when test="${exam.status == 'DONE'}"><span class="LicenseResultBadge ${exam.result == 'PASS' ? 'Pass' : 'Fail'}"><c:out value="${exam.result.label}" /></span></c:when>
                        <c:otherwise><c:out value="${exam.status.label}" /></c:otherwise>
                    </c:choose></td>
                    <td class="LicenseCertActions"><c:choose>
                        <c:when test="${exam.status == 'READY'}"><a class="Button Secondary" href="${pageContext.request.contextPath}/license/exam?examId=${exam.examId}">이어서 응시</a></c:when>
                        <c:otherwise><a class="Button Secondary" href="${pageContext.request.contextPath}/license/result?examId=${exam.examId}">결과 보기</a></c:otherwise>
                    </c:choose></td>
                </tr></c:forEach>
            </table></div>
        </c:otherwise>
    </c:choose>

    <section class="LicenseVerify" aria-labelledby="verify-title">
        <h3 class="SectionTitle" id="verify-title">인증서 진위 조회</h3>
        <form method="get" action="${pageContext.request.contextPath}/license/certificate">
            <label for="certNo">인증 번호</label>
            <input id="certNo" name="certNo" maxlength="20" required="required" placeholder="PL-로 시작하는 인증 번호" />
            <input class="Button" type="submit" value="조회" />
        </form>
    </section>
</div>
<div class="PageEnd"></div>
<%@ include file="../common/IncludeBottom.jsp"%>
