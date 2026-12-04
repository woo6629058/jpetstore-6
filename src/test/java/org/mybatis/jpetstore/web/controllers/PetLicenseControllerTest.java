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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Account;
import org.mybatis.jpetstore.domain.Exam;
import org.mybatis.jpetstore.domain.ExamStatus;
import org.mybatis.jpetstore.domain.KnowledgeArea;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.CatalogService;
import org.mybatis.jpetstore.service.ExamService;
import org.mybatis.jpetstore.service.GradingService;
import org.mybatis.jpetstore.service.StudyService;
import org.mybatis.jpetstore.web.controllers.AccountController.AccountSession;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PetLicenseControllerTest {

  @Mock
  private StudyService studyService;
  @Mock
  private ExamService examService;
  @Mock
  private GradingService gradingService;
  @Mock
  private CatalogService catalogService;
  @InjectMocks
  private PetLicenseController controller;
  private MockHttpSession session;

  @BeforeEach
  void session() {
    session = new MockHttpSession();
  }

  @Test
  void redirectsGuestToLoginAndRemembersStudyPage() {
    when(catalogService.getProduct("FI-FW-02")).thenReturn(new Product());
    assertThat(controller.study("FI-FW-02", session, new ExtendedModelMap())).isEqualTo("redirect:/account");
    assertThat(session.getAttribute("licenseReturnTo")).isEqualTo("/license/study?productId=FI-FW-02");
    verify(studyService, never()).getKnowledge(anyString());
  }

  @Test
  void rejectsGuestExamAccess() {
    assertThatThrownBy(() -> controller.exam(1L, session, new ExtendedModelMap()))
        .isInstanceOf(ResponseStatusException.class);
  }

  @Test
  void rejectsForgedStudyCompletion() {
    signIn();
    controller.token(session);
    assertThatThrownBy(() -> controller.complete("FI-FW-02", "forged", session))
        .isInstanceOf(ResponseStatusException.class);
    verify(studyService, never()).completeStudy(anyString(), anyString());
  }

  @Test
  void storesStudyCompletionForSessionMember() {
    signIn();
    String token = controller.token(session);
    assertThat(controller.complete("FI-FW-02", token, session))
        .isEqualTo("redirect:/license/study?productId=FI-FW-02#exam-guide");
    verify(studyService).completeStudy("j2ee", "FI-FW-02");
  }

  @Test
  void pendingResultDoesNotExposeAnswers() {
    signIn();
    Exam exam = new Exam();
    exam.setProductId("FI-FW-02");
    exam.setStatus(ExamStatus.GRADING_PENDING);
    when(examService.getOwnedExam("j2ee", 1L)).thenReturn(exam);
    ExtendedModelMap model = new ExtendedModelMap();
    assertThat(controller.result(1L, session, model)).isEqualTo("license/Result");
    assertThat(model).doesNotContainKeys("questions", "answers");
    verify(examService, never()).getAnswers("j2ee", 1L);
  }

  @Test
  void showsPreparationPageForProductWithoutStudyData() {
    signIn();
    when(catalogService.getProduct("FL-DSH-01")).thenReturn(new Product());
    doThrow(new IllegalStateException("자료 준비 중")).when(studyService).requireExamProduct("FL-DSH-01");
    when(studyService.getKnowledge("FL-DSH-01")).thenReturn(List.of());
    ExtendedModelMap model = new ExtendedModelMap();
    assertThat(controller.study("FL-DSH-01", session, model)).isEqualTo("license/Study");
    assertThat(model.get("studyReady")).isEqualTo(false);
    assertThat((java.util.Map<?, ?>) model.get("knowledgeByArea")).hasSize(KnowledgeArea.values().length);
    assertThat(model.get("preparationIssue").toString()).contains("자료를 준비");
    verify(examService, never()).getPreparationIssue(anyString());
    verify(studyService, never()).completeStudy(anyString(), anyString());
    verify(examService, never()).start(anyString(), anyString());
  }

  @Test
  void showsMissingPublishedQuestionsWithoutRecordingAnExam() {
    signIn();
    when(catalogService.getProduct("FI-FW-02")).thenReturn(new Product());
    when(studyService.getKnowledge("FI-FW-02")).thenReturn(List.of());
    when(examService.getPreparationIssue("FI-FW-02")).thenReturn("책임구매 분야의 발행 문제가 부족합니다.");
    ExtendedModelMap model = new ExtendedModelMap();
    assertThat(controller.study("FI-FW-02", session, model)).isEqualTo("license/Study");
    assertThat(model.get("studyReady")).isEqualTo(true);
    assertThat(model.get("preparationIssue")).isEqualTo("책임구매 분야의 발행 문제가 부족합니다.");
    verify(examService, never()).start(anyString(), anyString());
  }

  @Test
  void resetsGoldfishForSessionMemberAfterConfirmation() {
    signIn();
    String token = controller.token(session);
    assertThat(controller.resetGoldfish(token, true, session)).isEqualTo("redirect:/license/study?productId=FI-FW-02");
    verify(examService).resetGoldfishResults("j2ee");
  }

  @Test
  void rejectsResetWithoutConfirmation() {
    signIn();
    String token = controller.token(session);
    assertThatThrownBy(() -> controller.resetGoldfish(token, false, session)).isInstanceOf(IllegalStateException.class);
    verify(examService, never()).resetGoldfishResults(anyString());
  }

  @Test
  void rejectsResetWithForgedTokenOrGuestSession() {
    assertThatThrownBy(() -> controller.resetGoldfish("forged", true, session))
        .isInstanceOf(ResponseStatusException.class);
    signIn();
    controller.token(session);
    assertThatThrownBy(() -> controller.resetGoldfish("forged", true, session))
        .isInstanceOf(ResponseStatusException.class);
    verify(examService, never()).resetGoldfishResults(anyString());
  }

  @Test
  void goldfishAndKoiUseDifferentOriginalImages() {
    signIn();
    Product goldfish = new Product();
    goldfish.setProductId("FI-FW-02");
    Product koi = new Product();
    koi.setProductId("FI-FW-01");
    koi.setDescription("<image src=\"/jpetstore/images/fish3.gif\">Fresh Water fish from Japan");
    when(catalogService.getProduct("FI-FW-02")).thenReturn(goldfish);
    when(catalogService.getProduct("FI-FW-01")).thenReturn(koi);
    ExtendedModelMap goldfishModel = new ExtendedModelMap();
    ExtendedModelMap koiModel = new ExtendedModelMap();
    controller.study("FI-FW-02", session, goldfishModel);
    controller.study("FI-FW-01", session, koiModel);
    assertThat(goldfishModel.get("studyImage")).isEqualTo("fish2.gif");
    assertThat(koiModel.get("studyImage")).isEqualTo("fish3.gif");
  }

  private void signIn() {
    Account account = new Account();
    account.setUsername("j2ee");
    session.setAttribute("accountBean", new AccountSession(account, List.of(), true));
  }
}
