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
    <nav class="LicenseBreadcrumb" aria-label="현재 위치">Pet License<span>/</span><a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=${product.categoryId}"><c:out value="${product.categoryId}" /></a><span>/</span><a href="${pageContext.request.contextPath}/license/study?productId=${product.productId}"><c:out value="${product.name}" /></a><span>/</span>시험</nav>
    <div class="LicenseStudyIntro">
    <figure class="LicensePetPortrait">
        <img src="${pageContext.request.contextPath}/images/${studyImage}" alt="<c:out value='${product.name}' /> 상품 이미지" />
    </figure>
    <header class="LicenseHeading">
        <h2><c:out value="${product.name}" /> 시험</h2>
        <p class="LicenseLead">모든 문제에 답한 뒤 제출해 주세요.</p>
        <p class="LicenseMeta">전체 ${questions.size()}문제 <span>·</span> 총 100점 <span>·</span> 합격 기준 ${exam.passScore}점</p>
    </header>
    </div>
    <div class="LicensePanel"><p>모든 문제에 답변해 주세요. 제출 후에는 답변을 수정할 수 없습니다.</p><p>답변은 제출할 때 저장됩니다. 새로고침하거나 페이지를 벗어나면 입력 중인 답변은 사라질 수 있습니다.</p></div>
    <div id="exam-progress-panel" class="LicensePanel" hidden="hidden">
        <label for="exam-progress">답변 현황</label> <span id="exam-progress-text" aria-live="polite"></span>
        <progress id="exam-progress" max="${questions.size()}" value="0"></progress>
        <nav id="exam-question-nav" class="LicenseNav" aria-label="문제 바로가기"></nav>
    </div>
    <noscript><p>답변 진행률과 제출 전 확인은 JavaScript를 켜면 사용할 수 있습니다. 답변 입력과 제출은 그대로 가능합니다.</p></noscript>
    <p id="exam-validation-message" class="LicenseNotice" role="alert" hidden="hidden"></p>
    <form id="license-exam-form" method="post" action="${pageContext.request.contextPath}/license/exam/submit" accept-charset="UTF-8">
        <input type="hidden" name="examId" value="${exam.examId}" />
        <input type="hidden" name="licenseToken" value="${licenseToken}" />
        <c:forEach var="question" items="${questions}">
            <fieldset id="question-${question.seq}" class="LicenseQuestion" data-seq="${question.seq}">
                <legend>${question.seq}번 · <c:out value="${question.area.label}" /> · <c:out value="${question.type.label}" /> · ${question.points}점</legend>
                <p class="LicenseText"><strong><c:out value="${question.question}" /></strong></p>
                <span class="LicenseAnswerStatus" hidden="hidden">미답변</span>
                <c:choose>
                    <c:when test="${question.type == 'MULTIPLE_CHOICE'}"><c:forEach var="option" items="${question.options}" varStatus="optionStatus"><label class="LicenseOption"><input type="radio" name="answer_${question.examQuestionId}" value="${optionStatus.count}" required="required" /> ${optionStatus.count}. <c:out value="${option}" /></label></c:forEach></c:when>
                    <c:when test="${question.type == 'OX'}"><label class="LicenseOption"><input type="radio" name="answer_${question.examQuestionId}" value="O" required="required" /> O (맞음)</label><label class="LicenseOption"><input type="radio" name="answer_${question.examQuestionId}" value="X" required="required" /> X (틀림)</label></c:when>
                    <c:otherwise><label for="answer-${question.examQuestionId}">${question.seq}번 답변</label><textarea id="answer-${question.examQuestionId}" name="answer_${question.examQuestionId}" rows="4" maxlength="4000" required="required" aria-describedby="hint-${question.seq}"></textarea><p id="hint-${question.seq}" class="LicenseSource">공백만 입력할 수 없으며 최대 4,000자까지 작성할 수 있습니다.</p></c:otherwise>
                </c:choose>
            </fieldset>
        </c:forEach>
        <div class="LicenseActions FormActions"><input class="Button" id="exam-submit" type="submit" value="답변 확인 후 제출" /></div>
    </form>
    <dialog id="exam-submit-dialog" class="LicenseDialog" aria-labelledby="submit-dialog-title">
        <h3 class="SectionTitle" id="submit-dialog-title">시험을 제출할까요?</h3>
        <p>전체 ${questions.size()}문제에 답변했습니다. 제출 후 답변은 수정할 수 없습니다.</p>
        <p>제출하면 채점을 시작합니다. 결과 화면이 나타날 때까지 기다려 주세요.</p>
        <div class="LicenseActions FormActions"><button type="button" id="exam-submit-cancel">답변 다시 확인</button> <button type="button" id="exam-submit-confirm">제출 및 채점</button></div>
    </dialog>
</div>
<script src="${pageContext.request.contextPath}/js/license-exam.js?v=20261201" defer="defer"></script>
<div class="PageEnd"></div>
<%@ include file="../common/IncludeBottom.jsp"%>
