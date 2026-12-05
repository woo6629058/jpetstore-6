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
  "use strict";
  var form = document.getElementById("license-exam-form");
  if (!form) { return; }
  var questions = Array.from(form.querySelectorAll(".LicenseQuestion"));
  var progress = document.getElementById("exam-progress");
  var progressText = document.getElementById("exam-progress-text");
  var navigation = document.getElementById("exam-question-nav");
  var message = document.getElementById("exam-validation-message");
  var dialog = document.getElementById("exam-submit-dialog");
  var submitButton = document.getElementById("exam-submit");
  var confirmed = false;
  var submitting = false;
  var showErrors = false;
  var links = questions.map(function (question) {
    var link = document.createElement("a");
    link.href = "#" + question.id;
    navigation.appendChild(link);
    question.querySelector(".LicenseAnswerStatus").hidden = false;
    return link;
  });

  function update() {
    var unanswered = [];
    questions.forEach(function (question, index) {
      var text = question.querySelector("textarea");
      var answered = text ? text.value.trim().length > 0 : Boolean(question.querySelector("input:checked"));
      if (text) { text.setCustomValidity(text.value.length > 0 && !answered ? "공백이 아닌 답변을 입력해 주세요." : ""); }
      question.dataset.answered = String(answered);
      question.querySelector(".LicenseAnswerStatus").textContent = answered ? "답변 완료" : "미답변";
      links[index].textContent = question.dataset.seq + "번 · " + (answered ? "완료" : "미답변");
      links[index].dataset.answered = String(answered);
      if (!answered) { unanswered.push(question); }
    });
    progress.value = questions.length - unanswered.length;
    progressText.textContent = progress.value + " / " + questions.length + "문제 답변 완료";
    message.hidden = !showErrors || unanswered.length === 0;
    if (!message.hidden) {
      message.textContent = "미답변 문제: " + unanswered.map(function (question) { return question.dataset.seq + "번"; }).join(", ") + ". 모든 문제에 답변해 주세요.";
    }
    return unanswered;
  }

  document.getElementById("exam-progress-panel").hidden = false;
  form.addEventListener("input", update);
  form.addEventListener("change", update);
  form.addEventListener("invalid", function () { confirmed = false; showErrors = true; update(); }, true);
  form.addEventListener("submit", function (event) {
    if (submitting) { event.preventDefault(); return; }
    var unanswered = update();
    if (unanswered.length > 0) {
      event.preventDefault();
      showErrors = true;
      update();
      unanswered[0].querySelector("input, textarea").focus();
      return;
    }
    if (confirmed) {
      submitting = true;
      submitButton.disabled = true;
      submitButton.value = "답변 저장 및 채점 중…";
      return;
    }
    event.preventDefault();
    if (typeof dialog.showModal === "function") {
      dialog.showModal();
    } else if (window.confirm("모든 답변을 제출하고 채점할까요? 제출 후에는 수정할 수 없습니다.")) {
      confirmed = true;
      form.requestSubmit();
    }
  });
  document.getElementById("exam-submit-cancel").addEventListener("click", function () { dialog.close(); });
  document.getElementById("exam-submit-confirm").addEventListener("click", function () {
    confirmed = true;
    dialog.close();
    form.requestSubmit();
  });
  update();
}());
