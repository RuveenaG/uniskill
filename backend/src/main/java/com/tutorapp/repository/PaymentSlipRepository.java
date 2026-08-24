package com.tutorapp.repository;

import com.tutorapp.model.PaymentSlip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentSlipRepository extends JpaRepository<PaymentSlip, Long> {
    List<PaymentSlip> findByBookingIdOrderByUploadedAtDesc(Long bookingId);
}
