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

import java.io.IOException;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.mybatis.jpetstore.domain.Account;
import org.mybatis.jpetstore.domain.Answer;
import org.mybatis.jpetstore.domain.Certificate;
import org.mybatis.jpetstore.domain.Exam;
import org.mybatis.jpetstore.domain.ExamQuestion;
import org.mybatis.jpetstore.domain.ExamResult;
import org.mybatis.jpetstore.domain.ExamStatus;
import org.mybatis.jpetstore.domain.Knowledge;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.AccountService;
import org.mybatis.jpetstore.service.CatalogService;
import org.mybatis.jpetstore.service.CertificateService;
import org.mybatis.jpetstore.service.ExamService;
import org.mybatis.jpetstore.service.GradingService;
import org.mybatis.jpetstore.service.StudyService;
import org.mybatis.jpetstore.web.controllers.AccountController.AccountSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/** Member study, exam and grading screens using the existing catalog layout. */
@Controller
@RequestMapping("/license")
public class PetLicenseController {

  private static final Pattern PRODUCT_IMAGE = Pattern
      .compile("images/((?:bird|cat|dog|fish|snake|lizard)[1-6]\\.gif)");

  private final StudyService studyService;
  private final ExamService examService;
  private final GradingService gradingService;
  private final CatalogService catalogService;
  private final CertificateService certificateService;
  private final AccountService accountService;

  public PetLicenseController(StudyService studyService, ExamService examService, GradingService gradingService,
      CatalogService catalogService, CertificateService certificateService, AccountService accountService) {
    this.studyService = studyService;
    this.examService = examService;
    this.gradingService = gradingService;
    this.catalogService = catalogService;
    this.certificateService = certificateService;
    this.accountService = accountService;
  }

  @ModelAttribute("licenseToken")
  public String token(HttpSession session) {
    synchronized (session) {
      if (session.getAttribute("licenseToken") == null) {
        session.setAttribute("licenseToken", UUID.randomUUID().toString());
      }
      return (String) session.getAttribute("licenseToken");
    }
  }

  @GetMapping("/study")
  public String study(@RequestParam String productId, HttpSession session, Model model) {
    Product product = catalogService.getProduct(productId);
    if (product == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    if (!authenticated(session)) {
      if (productId.matches("[A-Za-z0-9-]{1,10}")) {
        session.setAttribute("licenseReturnTo", "/license/study?productId=" + productId);
      }
      return "redirect:/account";
    }
    boolean studyReady;
    try {
      studyService.requireExamProduct(productId);
      studyReady = true;
    } catch (IllegalStateException exception) {
      // Reading preparation status does not record study completion or create an exam.
      studyReady = false;
    }
    String userId = member(session);
    Map<KnowledgeArea, List<Knowledge>> grouped = studyService.getKnowledge(productId).stream().collect(
        Collectors.groupingBy(Knowledge::getArea, () -> new EnumMap<>(KnowledgeArea.class), Collectors.toList()));
    for (KnowledgeArea area : KnowledgeArea.values()) {
      grouped.putIfAbsent(area, List.of());
    }
    model.addAttribute("studyReady", studyReady);
    model.addAttribute("preparationIssue", studyReady ? examService.getPreparationIssue(productId)
        : "네 분야의 학습 자료를 준비하고 있습니다. 자료가 준비되면 학습 완료와 시험 응시가 가능합니다.");
    model.addAttribute("retryDays", examService.getRetryDays());
    model.addAttribute("knowledgeByArea", grouped);
    model.addAttribute("product", product);
    model.addAttribute("studyImage", studyImage(product));
    model.addAttribute("policy", studyService.getPolicy(productId));
    model.addAttribute("studyLog", studyService.getStudyLog(userId, productId));
    model.addAttribute("blockReason", examService.getBlockReason(userId, productId));
    model.addAttribute("activeExam", examService.getActiveExam(userId, productId));
    List<Exam> history = examService.getHistory(userId, productId);
    model.addAttribute("history", history);
    model.addAttribute("certificate",
        history.stream().filter(exam -> exam.getStatus() == ExamStatus.DONE && exam.getResult() == ExamResult.PASS)
            .findFirst().map(exam -> certificateService.issueForPassedExam(userId, exam.getExamId())).orElse(null));
    return "license/Study";
  }

  @PostMapping("/study/complete")
  public String complete(@RequestParam String productId, @RequestParam String licenseToken, HttpSession session) {
    checkToken(session, licenseToken);
    studyService.completeStudy(member(session), productId);
    // come back to the exam section so the member can start the exam right away
    return "redirect:/license/study?productId=" + productId + "#exam-guide";
  }

  @PostMapping("/exam/start")
  public String start(@RequestParam String productId, @RequestParam String licenseToken, HttpSession session) {
    checkToken(session, licenseToken);
    Exam exam = examService.start(member(session), productId);
    return "redirect:/license/exam?examId=" + exam.getExamId();
  }

  @GetMapping("/exam")
  public String exam(@RequestParam long examId, HttpSession session, Model model) {
    String userId = member(session);
    Exam exam = examService.getOwnedExam(userId, examId);
    if (exam.getStatus() != ExamStatus.READY) {
      return "redirect:/license/result?examId=" + examId;
    }
    model.addAttribute("exam", exam);
    Product product = catalogService.getProduct(exam.getProductId());
    model.addAttribute("product", product);
    model.addAttribute("studyImage", studyImage(product));
    model.addAttribute("questions", examService.getQuestions(userId, examId));
    return "license/Exam";
  }

  @PostMapping("/exam/submit")
  public String submit(@RequestParam long examId, @RequestParam String licenseToken,
      @RequestParam Map<String, String> parameters, HttpSession session) {
    checkToken(session, licenseToken);
    String userId = member(session);
    examService.submit(userId, examId, parameters);
    gradingService.grade(userId, examId);
    return "redirect:/license/result?examId=" + examId;
  }

  @PostMapping("/exam/regrade")
  public String regrade(@RequestParam long examId, @RequestParam String licenseToken, HttpSession session) {
    checkToken(session, licenseToken);
    gradingService.grade(member(session), examId);
    return "redirect:/license/result?examId=" + examId;
  }

  @GetMapping("/result")
  public String result(@RequestParam long examId, HttpSession session, Model model) {
    String userId = member(session);
    Exam exam = examService.getOwnedExam(userId, examId);
    if (exam.getStatus() == ExamStatus.READY) {
      return "redirect:/license/exam?examId=" + examId;
    }
    Account member = ((AccountSession) session.getAttribute("accountBean")).getAccount();
    model.addAttribute("memberName", displayName(member, userId));
    model.addAttribute("exam", exam);
    Product product = catalogService.getProduct(exam.getProductId());
    model.addAttribute("product", product);
    model.addAttribute("studyImage", studyImage(product));
    if (exam.getStatus() == ExamStatus.DONE && exam.getResult() == ExamResult.PASS) {
      model.addAttribute("certificate", certificateService.issueForPassedExam(userId, examId));
    }
    if (exam.getStatus() == ExamStatus.DONE) {
      List<ExamQuestion> questions = examService.getQuestions(userId, examId);
      Map<Long, Answer> answers = examService.getAnswers(userId, examId).stream()
          .collect(Collectors.toMap(Answer::getExamQuestionId, Function.identity()));
      Map<KnowledgeArea, Integer> scores = new EnumMap<>(KnowledgeArea.class);
      Map<KnowledgeArea, Integer> maxima = new EnumMap<>(KnowledgeArea.class);
      for (ExamQuestion question : questions) {
        scores.merge(question.getArea(), answers.get(question.getExamQuestionId()).getScore(), Integer::sum);
        maxima.merge(question.getArea(), question.getPoints(), Integer::sum);
      }
      Map<KnowledgeArea, Boolean> weakAreas = new LinkedHashMap<>();
      for (KnowledgeArea area : scores.keySet()) {
        weakAreas.put(area, scores.get(area) * 100 < maxima.get(area) * exam.getPassScore());
      }
      model.addAttribute("questions", questions);
      model.addAttribute("answers", answers);
      model.addAttribute("scores", scores);
      model.addAttribute("maxima", maxima);
      model.addAttribute("weakAreas", weakAreas);
    }
    return "license/Result";
  }

  @GetMapping("/certificates")
  public String certificates(HttpSession session, Model model) {
    String userId = member(session);
    List<Certificate> certificates = certificateService.getByUser(userId);
    List<Exam> exams = examService.getAllHistory(userId);
    Map<String, Product> products = new LinkedHashMap<>();
    for (Certificate certificate : certificates) {
      products.computeIfAbsent(certificate.getProductId(), catalogService::getProduct);
    }
    for (Exam exam : exams) {
      products.computeIfAbsent(exam.getProductId(), catalogService::getProduct);
    }
    model.addAttribute("certificates", certificates);
    model.addAttribute("exams", exams);
    model.addAttribute("certificateProducts", products);
    return "license/Certificates";
  }

  @GetMapping("/certificate")
  public String certificate(@RequestParam String certNo, Model model) {
    Certificate certificate = certificateService.getByNumber(certNo);
    if (certificate == null) {
      model.addAttribute("certNo", certNo);
      return "license/Certificate";
    }
    certificateView(certificate, model);
    model.addAttribute("holderName", mask(String.valueOf(model.getAttribute("holderName"))));
    return "license/Certificate";
  }

  @GetMapping("/certificate/print")
  public String printCertificate(@RequestParam String certNo, HttpSession session, Model model) {
    Certificate certificate = certificateService.getByNumber(certNo);
    String userId = member(session);
    if (certificate == null || !userId.equals(certificate.getUserId())) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    return certificateView(certificate, model);
  }

  private String certificateView(Certificate certificate, Model model) {
    Exam exam = examService.getOwnedExam(certificate.getUserId(), certificate.getExamId());
    Product product = catalogService.getProduct(certificate.getProductId());
    model.addAttribute("certificate", certificate);
    model.addAttribute("exam", exam);
    model.addAttribute("product", product);
    model.addAttribute("certificateImage", studyImage(product));
    model.addAttribute("holderName",
        displayName(accountService.getAccount(certificate.getUserId()), certificate.getUserId()));
    return "license/CertificatePrint";
  }

  /** The member's name if registered, otherwise the user id. */
  static String displayName(Account account, String userId) {
    if (account == null) {
      return userId;
    }
    String name = ((account.getFirstName() == null ? "" : account.getFirstName()) + " "
        + (account.getLastName() == null ? "" : account.getLastName())).trim();
    return name.isEmpty() ? userId : name;
  }

  /** Public verification shows only the first letter of each word (FR-10: no personal information). */
  static String mask(String name) {
    StringBuilder masked = new StringBuilder();
    for (String word : name.trim().split("\\s+")) {
      if (masked.length() > 0) {
        masked.append(' ');
      }
      masked.append(word, 0, Math.min(1, word.length())).append("*".repeat(Math.max(0, word.length() - 1)));
    }
    return masked.toString();
  }

  /**
   * A signed-out visitor goes to the sign-in page instead of a bare 401 page; other statuses keep Tomcat's error page.
   */
  @ExceptionHandler(ResponseStatusException.class)
  public String status(ResponseStatusException exception, HttpServletResponse response) throws IOException {
    if (exception.getStatus() == HttpStatus.UNAUTHORIZED) {
      return "redirect:/account";
    }
    response.sendError(exception.getRawStatusCode());
    return null;
  }

  @ExceptionHandler(IllegalStateException.class)
  public String invalidState(IllegalStateException exception, Model model) {
    model.addAttribute("message", exception.getMessage());
    return "common/Error";
  }

  private String studyImage(Product product) {
    if (product == null) {
      return "fish_icon.gif";
    }
    if ("FI-FW-02".equals(product.getProductId())) {
      return "fish2.gif";
    }
    if (product.getDescription() != null) {
      Matcher image = PRODUCT_IMAGE.matcher(product.getDescription());
      if (image.find()) {
        return image.group(1);
      }
    }
    return switch (String.valueOf(product.getCategoryId())) {
      case "DOGS" -> "dogs_icon.gif";
      case "CATS" -> "cats_icon.gif";
      case "BIRDS" -> "birds_icon.gif";
      case "REPTILES" -> "reptiles_icon.gif";
      default -> "fish_icon.gif";
    };
  }

  private boolean authenticated(HttpSession session) {
    return session.getAttribute("accountBean") instanceof AccountSession account && account.isAuthenticated();
  }

  private String member(HttpSession session) {
    if (!authenticated(session)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
    }
    return ((AccountSession) session.getAttribute("accountBean")).getAccount().getUsername();
  }

  private void checkToken(HttpSession session, String provided) {
    member(session);
    if (!provided.equals(session.getAttribute("licenseToken"))) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
  }
}
