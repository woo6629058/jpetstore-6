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
package org.mybatis.jpetstore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Certificate;
import org.mybatis.jpetstore.domain.Exam;
import org.mybatis.jpetstore.domain.ExamResult;
import org.mybatis.jpetstore.domain.ExamStatus;
import org.mybatis.jpetstore.mapper.CertificateMapper;
import org.mybatis.jpetstore.mapper.ExamMapper;

@ExtendWith(MockitoExtension.class)
class CertificateServiceTest {

  @Mock
  private CertificateMapper certificateMapper;

  @Mock
  private ExamMapper examMapper;

  @InjectMocks
  private CertificateService service;

  @Test
  void issuesCertificateForOwnPassedExam() {
    when(examMapper.getExamForUpdate(1L)).thenReturn(exam("j2ee", ExamStatus.DONE, ExamResult.PASS));

    Certificate certificate = service.issueForPassedExam("j2ee", 1L);

    assertThat(certificate.getCertNo()).matches("PL-[0-9A-F]{16}");
    assertThat(certificate.getProductId()).isEqualTo("FI-FW-02");
    assertThat(certificate.getScore()).isEqualTo(90);
    verify(certificateMapper).insertCertificate(certificate);
  }

  @Test
  void returnsExistingCertificateInsteadOfIssuingAgain() {
    Certificate existing = new Certificate();
    when(examMapper.getExamForUpdate(1L)).thenReturn(exam("j2ee", ExamStatus.DONE, ExamResult.PASS));
    when(certificateMapper.getCertificateByExam(1L)).thenReturn(existing);

    assertThat(service.issueForPassedExam("j2ee", 1L)).isSameAs(existing);
    verify(certificateMapper, never()).insertCertificate(any());
  }

  @Test
  void rejectsFailedOrOtherMembersExam() {
    when(examMapper.getExamForUpdate(1L)).thenReturn(exam("j2ee", ExamStatus.DONE, ExamResult.FAIL));
    when(examMapper.getExamForUpdate(2L)).thenReturn(exam("ACID", ExamStatus.DONE, ExamResult.PASS));

    assertThatThrownBy(() -> service.issueForPassedExam("j2ee", 1L)).isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(() -> service.issueForPassedExam("j2ee", 2L)).isInstanceOf(IllegalStateException.class);
    verify(certificateMapper, never()).insertCertificate(any());
  }

  @Test
  void purchaseNeedsSignedInMemberWithCertificate() {
    when(certificateMapper.getCertificateByUserAndProduct("j2ee", "FI-FW-02")).thenReturn(new Certificate());

    assertThat(service.canPurchase("j2ee", "FI-FW-02")).isTrue();
    assertThat(service.canPurchase("j2ee", "AV-CB-01")).isFalse();
    assertThat(service.canPurchase(null, "FI-FW-02")).isFalse();
    assertThatThrownBy(() -> service.requirePurchaseEligibility("j2ee", "AV-CB-01"))
        .isInstanceOf(IllegalStateException.class).hasMessageContaining("AV-CB-01");
  }

  @Test
  void lookupRejectsMalformedNumbers() {
    assertThat(service.getByNumber("not-a-number")).isNull();
    assertThat(service.getByNumber("PL-20261205-0001")).isNull();
    assertThat(service.getByNumber(null)).isNull();
    verify(certificateMapper, never()).getCertificateByCertNo(any());
  }

  private static Exam exam(String userId, ExamStatus status, ExamResult result) {
    Exam exam = new Exam();
    exam.setUserId(userId);
    exam.setProductId("FI-FW-02");
    exam.setStatus(status);
    exam.setResult(result);
    exam.setTotalScore(90);
    exam.setSubmittedAt(new Date());
    return exam;
  }
}
