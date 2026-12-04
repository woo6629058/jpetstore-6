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
<style>
    .PetCertStage { padding: 24px 12px 10px; background: #f3f1eb; }
    .PetCertificate { position: relative; box-sizing: border-box; width: min(100%, 180mm); min-height: 264mm; margin: 0 auto; padding: 14mm 16mm 12mm; overflow: hidden; border: 1px solid #c7a85f; outline: 1px solid #e3d5ad; outline-offset: -8px; background: #fffefa; color: #182b3c; text-align: center; box-shadow: 0 16px 42px rgba(37, 43, 48, .14); }
    .PetCertificate:before, .PetCertificate:after { position: absolute; left: 50%; width: 44mm; height: 1px; background: linear-gradient(90deg, transparent, #b8954f, transparent); content: ""; transform: translateX(-50%); }
    .PetCertificate:before { top: 8mm; } .PetCertificate:after { bottom: 8mm; }
    .PetCertHeader { display: flex; justify-content: space-between; color: #766944; font: 9pt Georgia, serif; letter-spacing: .12em; }
    .PetCertMedal { width: 78mm; margin: 3mm auto 2mm; }
    .PetCertMedal img { display: block; width: 100%; height: auto; }
    .PetCertificate h1 { margin: 0 0 2mm; color: #172c3d; font-family: inherit; font-size: 34pt; font-weight: 700; letter-spacing: .25em; }
    .PetCertSubtitle { margin: 0; color: #967739; font-size: 13pt; letter-spacing: .28em; }
    .PetCertRule { width: 60mm; height: 1px; margin: 7mm auto; background: linear-gradient(90deg, transparent, #cfb36c, transparent); }
    .PetCertLead { margin: 0; color: #68737b; font-size: 11pt; line-height: 1.9; }
    .PetCertUser { margin: 4mm 0 0; color: #182b3c; font-size: 18pt; font-weight: 700; letter-spacing: .08em; }
    .PetCertAnimalLabel { margin: 8mm 0 2mm; color: #89764a; font-size: 9pt; letter-spacing: .18em; }
    .PetCertAnimalLine { display: flex; align-items: center; justify-content: space-between; width: 100%; max-width: 110mm; margin: 3mm auto; text-align: left; }
    .PetCertAnimalPhoto { display: block; width: 34mm; height: 34mm; flex: 0 0 34mm; border: 0; border-radius: 4px; object-fit: cover; object-position: center; }
    .PetCertAnimalFallback { display: grid; width: 34mm; height: 34mm; flex: 0 0 34mm; place-items: center; color: #a38b50; font: 700 24pt Georgia, serif; }
    .PetCertAnimal { margin: 0; color: #172c3d; font-size: 25pt; font-weight: 700; letter-spacing: .06em; }
    .PetCertProductId { display: inline-block; margin-top: 2mm; padding: 1.5mm 4mm; border: 1px solid #ded4bb; border-radius: 20px; color: #68737b; font: 9pt Arial, sans-serif; letter-spacing: .12em; }
    .PetCertScores { display: flex; width: 100%; margin: 9mm auto 7mm; border: 1px solid #e4dece; background: #faf8f2; }
    .PetCertScores div { flex: 1; padding: 5mm 3mm; }
    .PetCertScores div + div { border-left: 1px solid #e4dece; }
    .PetCertScores span { display: block; margin-bottom: 2mm; color: #81785f; font-size: 9pt; letter-spacing: .12em; }
    .PetCertScores strong { color: #192f42; font: 700 23pt Georgia, serif; }
    .PetCertScores small { margin-left: 1mm; color: #6f7478; font: 10pt sans-serif; }
    .PetCertFooter { display: flex; align-items: end; justify-content: space-between; gap: 8mm; margin-top: 10mm; padding-top: 6mm; border-top: 1px solid #e5dfd1; text-align: left; }
    .PetCertDateLabel, .PetCertIssuerLabel { display: block; margin-bottom: 2mm; color: #89764a; font-size: 8pt; letter-spacing: .16em; }
    .PetCertDate { color: #344655; font-size: 11pt; }
    .PetCertIssuer { color: #172c3d; font: 700 15pt Georgia, serif; letter-spacing: .1em; }
    .PetCertStamp { display: grid; width: 22mm; height: 22mm; flex: 0 0 22mm; place-items: center; border: 1px solid #cdb66f; border-radius: 50%; color: #a78b43; font: 700 7pt Georgia, serif; letter-spacing: .08em; }
    .PetCertActions { display: flex; justify-content: center; width: 100%; padding: 18px 0 26px; }
    .PetCertDownload { min-width: 190px; padding: 12px 22px; border: 0; border-radius: 24px; background: #20394e; color: #fff; font-size: 11pt; cursor: pointer; box-shadow: 0 6px 16px rgba(32, 57, 78, .2); }
    .PetCertDownload:hover { background: #31546e; }
    .PetCertDownload:disabled { opacity: .65; cursor: wait; }
    .PetCertStatus { min-height: 1.4em; color: #53616b; font-size: 10pt; text-align: center; }
    @media (max-width: 640px) { .PetCertificate { padding: 12mm 10mm; } .PetCertificate h1 { font-size: 27pt; } .PetCertFooter { gap: 3mm; } }
</style>
<div id="Catalog" class="License PetCertStage">
  <article id="PetCertificate" class="PetCertificate">
    <header class="PetCertHeader"><span>No. <c:out value="${certificate.certNo}" /></span><span>ADOPTION READINESS</span></header>
    <div class="PetCertMedal" aria-hidden="true"><img src="${pageContext.request.contextPath}/images/jpetstore-adoption-medal.png" alt="" /></div>
    <h1>인 증 서</h1>
    <p class="PetCertSubtitle">입양 준비 인증</p>
    <div class="PetCertRule"></div>
    <p class="PetCertLead">아래 인증자는 해당 동물의 돌봄 지식 시험에 합격하여<br />책임 있는 입양 준비를 마쳤음을 확인합니다.</p>
    <p class="PetCertUser"><c:out value="${certificate.userId}" /></p>
    <p class="PetCertAnimalLabel">CERTIFIED ANIMAL</p>
    <div class="PetCertAnimalLine">
      <div><p class="PetCertAnimal"><c:out value="${product.name}" /></p><span class="PetCertProductId"><c:out value="${certificate.productId}" /></span></div>
      <c:choose><c:when test="${not empty certificateImage}"><img class="PetCertAnimalPhoto" src="${pageContext.request.contextPath}/images/${certificateImage}" alt="${product.name}" crossorigin="anonymous" /></c:when><c:otherwise><span class="PetCertAnimalFallback" aria-hidden="true">J</span></c:otherwise></c:choose>
    </div>
    <section class="PetCertScores" aria-label="시험 점수">
      <div><span>나의 합격 점수</span><strong>${certificate.score}</strong><small>점</small></div>
      <div><span>합격 기준 점수</span><strong>${exam.passScore}</strong><small>점</small></div>
    </section>
    <footer class="PetCertFooter">
      <div><span class="PetCertDateLabel">CERTIFIED ON</span><span class="PetCertDate"><fmt:formatDate value="${exam.submittedAt}" pattern="yyyy년 MM월 dd일" timeZone="Asia/Seoul" /></span></div>
      <div><span class="PetCertIssuerLabel">ISSUED BY</span><span class="PetCertIssuer">jpetstore</span></div>
      <div class="PetCertStamp" aria-hidden="true">J<br />PETSTORE</div>
    </footer>
  </article>
  <div class="PetCertActions FormActions"><button id="downloadCertificatePdf" class="PetCertDownload" type="button" data-file-name="jpetstore-certificate-${certificate.certNo}.pdf">인증서 다운로드</button></div>
  <p id="certificatePdfStatus" class="PetCertStatus" role="status" aria-live="polite"></p>
</div>
<script src="https://cdn.jsdelivr.net/npm/html2canvas@1.4.1/dist/html2canvas.min.js" defer="defer"></script>
<script src="https://cdn.jsdelivr.net/npm/jspdf@2.5.2/dist/jspdf.umd.min.js" defer="defer"></script>
<script src="${pageContext.request.contextPath}/js/certificate-pdf.js?v=20261204-2" defer="defer"></script>
<div class="PageEnd"></div><%@ include file="../common/IncludeBottom.jsp"%>
