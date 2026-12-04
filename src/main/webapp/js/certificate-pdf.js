/*
 *    Copyright 2010-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
(function () {
  const button = document.getElementById("downloadCertificatePdf");
  const certificate = document.getElementById("PetCertificate");
  const status = document.getElementById("certificatePdfStatus");

  if (!button || !certificate || !status) {
    return;
  }

  button.addEventListener("click", async function () {
    if (typeof window.html2canvas !== "function" || !window.jspdf || !window.jspdf.jsPDF) {
      status.textContent = "PDF 구성요소를 불러오지 못했습니다. 인터넷 연결 후 다시 시도해 주세요.";
      return;
    }

    button.disabled = true;
    button.textContent = "PDF 만드는 중…";
    status.textContent = "인증서를 고해상도 PDF로 변환하고 있습니다.";

    try {
      await document.fonts.ready;
      await Promise.all(Array.from(certificate.querySelectorAll("img"), function (image) {
        if (image.complete) {
          return Promise.resolve();
        }
        return new Promise(function (resolve) {
          image.addEventListener("load", resolve, { once: true });
          image.addEventListener("error", resolve, { once: true });
        });
      }));

      const captureScale = 2;
      const marginMm = 3;
      const canvas = await window.html2canvas(certificate, {
        scale: captureScale,
        windowWidth: 900,
        windowHeight: 1600,
        scrollX: 0,
        scrollY: 0,
        useCORS: true,
        allowTaint: false,
        backgroundColor: "#fffefa",
        imageTimeout: 15000,
        logging: false,
        onclone: function (clonedDocument) {
          const clonedCertificate = clonedDocument.getElementById("PetCertificate");
          if (clonedCertificate) {
            clonedCertificate.style.width = "180mm";
            clonedCertificate.style.maxWidth = "none";
            clonedCertificate.style.minHeight = "264mm";
            clonedCertificate.style.margin = "0";
          }
        }
      });
      const widthMm = canvas.width / captureScale * 25.4 / 96;
      const heightMm = canvas.height / captureScale * 25.4 / 96;
      const pdf = new window.jspdf.jsPDF({
        orientation: "portrait",
        unit: "mm",
        format: [widthMm + marginMm * 2, heightMm + marginMm * 2],
        compress: true
      });

      pdf.addImage(canvas.toDataURL("image/png"), "PNG", marginMm, marginMm, widthMm, heightMm, undefined, "FAST");
      pdf.save(button.dataset.fileName || "jpetstore-certificate.pdf");
      status.textContent = "인증서를 다운로드했습니다.";
    } catch (error) {
      console.error("Certificate PDF download failed:", error);
      status.textContent = "PDF 생성에 실패했습니다. 잠시 후 다시 시도해 주세요.";
    } finally {
      button.disabled = false;
      button.textContent = "인증서 다운로드";
    }
  });
})();
