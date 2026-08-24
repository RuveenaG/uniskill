package com.tutorapp.repository;

import com.tutorapp.model.BookingSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingSessionRepository extends JpaRepository<BookingSession, Long> {
    List<BookingSession> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<BookingSession> findByTutorIdOrderByCreatedAtDesc(Long tutorId);
}
