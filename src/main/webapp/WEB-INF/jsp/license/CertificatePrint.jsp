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
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/certificate.css?v=20261205-2" />

<div class="CertPage">
    <div class="CertToolbar CertNoPrint">
        <a class="CertBack" href="${pageContext.request.contextPath}/license/certificates">My Licenses</a>
        <button class="CertPrintButton" type="button" onclick="window.print()">PDF 저장</button>
    </div>

    <article class="CertSheet">
        <header class="CertHeader">
            <p class="CertBrand">JPetStore</p>
            <p class="CertService">책임 있는 입양을 위한 Pet License</p>
        </header>

        <section class="CertTitle">
            <div class="CertTitleIcon" aria-hidden="true">
                <svg viewBox="0 0 24 24" width="30" height="30" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3l7 3v5c0 4.5-3 8.3-7 10-4-1.7-7-5.5-7-10V6l7-3z" /><path d="M8.5 12l2.5 2.5 4.5-5" /></svg>
            </div>
            <h1>입양 준비 인증서</h1>
            <p class="CertSubtitle">PET LICENSE CERTIFICATE</p>
        </section>

        <section class="CertNumber">인증 번호<strong><c:out value="${certificate.certNo}" /></strong></section>

        <p class="CertStatement"><strong><c:out value="${holderName}" /></strong> 님은 아래 동물의 사전학습과 시험을 마치고<br />입양 준비를 마쳤음을 인증합니다.</p>

        <dl class="CertInfo">
            <div class="CertRow"><dt>인증 동물</dt><dd>
                <span class="CertAnimal">
                    <c:if test="${not empty certificateImage}"><img src="${pageContext.request.contextPath}/images/${certificateImage}" alt="" /></c:if>
                    <span><c:out value="${product.name}" /><small><c:out value="${certificate.productId}" /></small></span>
                </span>
            </dd></div>
            <div class="CertRow"><dt>시험 점수</dt><dd>${certificate.score}점 <span class="CertMuted">(합격 기준 ${exam.passScore}점)</span></dd></div>
            <div class="CertRow"><dt>합격일</dt><dd><fmt:formatDate value="${certificate.issuedAt}" pattern="yyyy년 M월 d일" timeZone="Asia/Seoul" /></dd></div>
            <div class="CertRow"><dt>인증자</dt><dd><c:out value="${holderName}" /></dd></div>
        </dl>

        <p class="CertNotice">이 인증서가 있는 회원은 JPetStore에서 위 동물을 구매할 수 있습니다.</p>

        <footer class="CertFooter">
            <p class="CertIssuer"><strong>JPetStore</strong><span>Pet License 발급</span></p>
            <p class="CertDisclaimer">본 인증서는 JPetStore 서비스의 학습·시험 기록을 바탕으로 발급된 확인용 문서이며, 법적 자격증이 아닙니다.<br />진위 확인: My Licenses &gt; 인증서 진위 조회에서 인증 번호로 확인할 수 있습니다.</p>
        </footer>
    </article>

    <p class="CertHint CertNoPrint">인쇄 창에서 대상을 <strong>PDF로 저장</strong>으로 선택해 주세요.</p>
</div>

<script>document.title = "PetLicense_${certificate.certNo}";</script>
<%@ include file="../common/IncludeBottom.jsp"%>
