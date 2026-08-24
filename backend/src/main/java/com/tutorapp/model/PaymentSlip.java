package com.tutorapp.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_slips")
public class PaymentSlip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "booking_id")
    private BookingSession booking;

    private String uploadedFile; // path to file

    private LocalDateTime uploadedAt = LocalDateTime.now();

    // PENDING, APPROVED, REJECTED
    private String reviewStatus = "PENDING";

    private LocalDateTime reviewedAt;

    @ManyToOne
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    public PaymentSlip() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BookingSession getBooking() { return booking; }
    public void setBooking(BookingSession booking) { this.booking = booking; }
    public String getUploadedFile() { return uploadedFile; }
    public void setUploadedFile(String uploadedFile) { this.uploadedFile = uploadedFile; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
    public String getReviewStatus() { return reviewStatus; }
    public void setReviewStatus(String reviewStatus) { this.reviewStatus = reviewStatus; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User reviewedBy) { this.reviewedBy = reviewedBy; }
}
