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
package org.mybatis.jpetstore.web.controllers;

import javax.servlet.http.HttpSession;

import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Question;
import org.mybatis.jpetstore.domain.QuestionStatus;
import org.mybatis.jpetstore.domain.QuestionType;
import org.mybatis.jpetstore.service.QuestionReviewService;
import org.mybatis.jpetstore.service.ReviewResult;
import org.mybatis.jpetstore.web.controllers.AccountController.AccountSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin question bank screens (FR-14). Access is checked by AdminInterceptor (/admin/**).
 */
@Controller
@RequestMapping("/admin/questions")
public class AdminQuestionController {

  private static final String LIST_VIEW = "admin/QuestionList";
  private static final String FORM_VIEW = "admin/QuestionForm";
  private static final String REDIRECT_PREFIX = "redirect:/admin/questions/";

  private final QuestionReviewService questionReviewService;

  public AdminQuestionController(QuestionReviewService questionReviewService) {
    this.questionReviewService = questionReviewService;
  }

  /**
   * Question list with search conditions and published question coverage by product.
   *
   * @return the view name
   */
  @GetMapping({ "", "/" })
  public String list(@RequestParam(value = "productId", required = false) String productId,
      @RequestParam(value = "area", required = false) KnowledgeArea area,
      @RequestParam(value = "type", required = false) QuestionType type,
      @RequestParam(value = "status", required = false) QuestionStatus status, Model model) {
    String product = productId == null || productId.isBlank() ? null : productId;
    model.addAttribute("questionList", questionReviewService.searchQuestions(product, area, type, status));
    model.addAttribute("coverageList", questionReviewService.getCoverageList());
    addOptions(model);
    return LIST_VIEW;
  }

  @GetMapping("/new")
  public String newForm(@RequestParam("productId") String productId, Model model) {
    QuestionForm form = new QuestionForm();
    form.setProductId(productId);
    form.setType(QuestionType.MULTIPLE_CHOICE);
    form.setDifficulty(Difficulty.NORMAL);
    form.setPoints(10);
    return showForm(form, null, model);
  }

  @PostMapping("/new")
  public String create(@ModelAttribute("questionForm") QuestionForm form, Model model,
      RedirectAttributes redirectAttributes) {
    ReviewResult result = questionReviewService.createQuestion(form.toQuestion());
    if (!result.isSuccess()) {
      model.addAttribute("errors", result.getErrors());
      return showForm(form, null, model);
    }
    redirectAttributes.addFlashAttribute("message", "문제를 검수 대기 상태로 등록했습니다.");
    return REDIRECT_PREFIX + result.getQuestionId();
  }

  @GetMapping("/{questionId}")
  public String detail(@PathVariable("questionId") long questionId, Model model) {
    Question question = questionReviewService.getQuestion(questionId);
    if (question == null) {
      return "redirect:/admin/questions";
    }
    return showForm(QuestionForm.from(question), question, model);
  }

  @PostMapping("/{questionId}")
  public String update(@PathVariable("questionId") long questionId, @ModelAttribute("questionForm") QuestionForm form,
      Model model, RedirectAttributes redirectAttributes) {
    Question question = questionReviewService.getQuestion(questionId);
    if (question == null) {
      return "redirect:/admin/questions";
    }
    form.setProductId(question.getProductId());
    ReviewResult result = questionReviewService.updateDraft(questionId, form.toQuestion());
    if (!result.isSuccess()) {
      model.addAttribute("errors", result.getErrors());
      return showForm(form, question, model);
    }
    redirectAttributes.addFlashAttribute("message", "수정했습니다.");
    return REDIRECT_PREFIX + questionId;
  }

  @PostMapping("/{questionId}/publish")
  public String publish(@PathVariable("questionId") long questionId, HttpSession session,
      RedirectAttributes redirectAttributes) {
    return afterAction(questionReviewService.publish(questionId, adminId(session)), questionId, "발행했습니다.",
        redirectAttributes);
  }

  @PostMapping("/{questionId}/reject")
  public String reject(@PathVariable("questionId") long questionId,
      @RequestParam(value = "rejectReason", required = false) String rejectReason, HttpSession session,
      RedirectAttributes redirectAttributes) {
    return afterAction(questionReviewService.reject(questionId, adminId(session), rejectReason), questionId, "반려했습니다.",
        redirectAttributes);
  }

  @PostMapping("/{questionId}/retire")
  public String retire(@PathVariable("questionId") long questionId, HttpSession session,
      RedirectAttributes redirectAttributes) {
    return afterAction(questionReviewService.retire(questionId, adminId(session)), questionId,
        "회수했습니다. 이후 시험에는 출제되지 않습니다.", redirectAttributes);
  }

  @PostMapping("/{questionId}/copy")
  public String copy(@PathVariable("questionId") long questionId, RedirectAttributes redirectAttributes) {
    return afterAction(questionReviewService.copyAsDraft(questionId), questionId,
        "복사본을 검수 대기 상태로 만들었습니다. 수정한 뒤 발행해 주세요.", redirectAttributes);
  }

  private static String afterAction(ReviewResult result, long questionId, String message,
      RedirectAttributes redirectAttributes) {
    if (result.isSuccess()) {
      redirectAttributes.addFlashAttribute("message", message);
      return REDIRECT_PREFIX + result.getQuestionId();
    }
    redirectAttributes.addFlashAttribute("errors", result.getErrors());
    return REDIRECT_PREFIX + questionId;
  }

  private String showForm(QuestionForm form, Question question, Model model) {
    model.addAttribute("questionForm", form);
    model.addAttribute("question", question);
    model.addAttribute("editable", question == null || question.getStatus() == QuestionStatus.DRAFT);
    model.addAttribute("knowledgeList", questionReviewService.getKnowledgeList(form.getProductId()));
    addOptions(model);
    return FORM_VIEW;
  }

  private static void addOptions(Model model) {
    model.addAttribute("areas", KnowledgeArea.values());
    model.addAttribute("types", QuestionType.values());
    model.addAttribute("difficulties", Difficulty.values());
    model.addAttribute("statuses", QuestionStatus.values());
  }

  private static String adminId(HttpSession session) {
    AccountSession accountSession = (AccountSession) session.getAttribute("accountBean");
    return accountSession.getAccount().getUsername();
  }

}
