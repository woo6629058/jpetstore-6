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

import org.mybatis.jpetstore.domain.Difficulty;
import org.mybatis.jpetstore.domain.QuestionType;
import org.mybatis.jpetstore.service.GenerationResult;
import org.mybatis.jpetstore.service.QuestionGenerationService;
import org.mybatis.jpetstore.service.QuestionReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Admin screen to generate question drafts with AI (FR-04). Access is checked by AdminInterceptor (/admin/**).
 */
@Controller
@RequestMapping("/admin/questions/generate")
public class AdminQuestionGenerationController {

  private static final String VIEW = "admin/QuestionGenerate";

  private final QuestionGenerationService questionGenerationService;
  private final QuestionReviewService questionReviewService;

  public AdminQuestionGenerationController(QuestionGenerationService questionGenerationService,
      QuestionReviewService questionReviewService) {
    this.questionGenerationService = questionGenerationService;
    this.questionReviewService = questionReviewService;
  }

  @GetMapping({ "", "/" })
  public String form(@RequestParam("productId") String productId, Model model) {
    return show(productId, null, QuestionType.MULTIPLE_CHOICE, Difficulty.NORMAL, 10, 3, model);
  }

  @PostMapping({ "", "/" })
  public String generate(@RequestParam("productId") String productId,
      @RequestParam(value = "knowledgeId", required = false) Long knowledgeId,
      @RequestParam(value = "type", required = false) QuestionType type,
      @RequestParam(value = "difficulty", required = false) Difficulty difficulty,
      @RequestParam(value = "points", defaultValue = "0") int points,
      @RequestParam(value = "count", defaultValue = "0") int count, Model model) {
    GenerationResult result = questionGenerationService.generate(productId, knowledgeId, type, difficulty, points,
        count);
    model.addAttribute("result", result);
    return show(productId, knowledgeId, type, difficulty, points, count, model);
  }

  private String show(String productId, Long knowledgeId, QuestionType type, Difficulty difficulty, int points,
      int count, Model model) {
    model.addAttribute("productId", productId);
    model.addAttribute("knowledgeId", knowledgeId);
    model.addAttribute("type", type);
    model.addAttribute("difficulty", difficulty);
    model.addAttribute("points", points);
    model.addAttribute("count", count);
    model.addAttribute("maxCount", QuestionGenerationService.MAX_COUNT);
    model.addAttribute("knowledgeList", questionReviewService.getKnowledgeList(productId));
    model.addAttribute("types", QuestionType.values());
    model.addAttribute("difficulties", Difficulty.values());
    return VIEW;
  }

}
