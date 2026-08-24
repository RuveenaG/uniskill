package com.tutorapp.repository;

import com.tutorapp.model.ChatThread;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChatThreadRepository extends JpaRepository<ChatThread, Long> {
    Optional<ChatThread> findByBookingId(Long bookingId);
}
