package com.tutorapp.repository;

import com.tutorapp.model.LessonPaymentSlip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonPaymentSlipRepository extends JpaRepository<LessonPaymentSlip, Long> {
    List<LessonPaymentSlip> findByPurchaseIdOrderByUploadedAtDesc(Long purchaseId);
}
