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

import java.util.List;
import java.util.UUID;

import org.mybatis.jpetstore.domain.Certificate;
import org.mybatis.jpetstore.domain.Exam;
import org.mybatis.jpetstore.domain.ExamResult;
import org.mybatis.jpetstore.domain.ExamStatus;
import org.mybatis.jpetstore.mapper.CertificateMapper;
import org.mybatis.jpetstore.mapper.ExamMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Issues and verifies adoption readiness certificates. */
@Service
public class CertificateService {

  private final CertificateMapper certificateMapper;
  private final ExamMapper examMapper;

  public CertificateService(CertificateMapper certificateMapper, ExamMapper examMapper) {
    this.certificateMapper = certificateMapper;
    this.examMapper = examMapper;
  }

  @Transactional
  public Certificate issueForPassedExam(String userId, long examId) {
    Exam exam = examMapper.getExamForUpdate(examId);
    if (exam == null || !userId.equals(exam.getUserId()) || exam.getStatus() != ExamStatus.DONE
        || exam.getResult() != ExamResult.PASS) {
      throw new IllegalStateException("합격한 본인 시험에 대해서만 인증서를 발급할 수 있습니다.");
    }
    Certificate existing = certificateMapper.getCertificateByExam(examId);
    if (existing != null) {
      return existing;
    }
    Certificate certificate = new Certificate();
    certificate.setCertNo("PL-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
    certificate.setExamId(examId);
    certificate.setUserId(userId);
    certificate.setProductId(exam.getProductId());
    certificate.setScore(exam.getTotalScore());
    certificate.setIssuedAt(exam.getSubmittedAt());
    certificateMapper.insertCertificate(certificate);
    return certificate;
  }

  public Certificate getByNumber(String certNo) {
    if (certNo == null) {
      return null;
    }
    String normalized = certNo.trim().toUpperCase();
    if (!normalized.matches("(PL-)?[0-9A-F]{16}")) {
      return null;
    }
    return certificateMapper.getCertificateByCertNo(normalized);
  }

  public List<Certificate> getByUser(String userId) {
    return certificateMapper.getCertificateListByUser(userId);
  }

  public boolean hasCertificate(String userId, String productId) {
    return certificateMapper.getCertificateByUserAndProduct(userId, productId) != null;
  }

  public boolean canPurchase(String userId, String productId) {
    return userId != null && hasCertificate(userId, productId);
  }

  public void requirePurchaseEligibility(String userId, String productId) {
    if (!canPurchase(userId, productId)) {
      throw new IllegalStateException("이 동물은 입양 인증서를 발급받은 회원만 주문할 수 있습니다: " + productId);
    }
  }
}
