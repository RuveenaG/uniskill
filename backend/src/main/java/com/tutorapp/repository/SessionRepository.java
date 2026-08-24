package com.tutorapp.repository;

import com.tutorapp.model.Session;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findByStatusOrderByCreatedAtDesc(String status);
    List<Session> findByTutorIdOrderByCreatedAtDesc(Long tutorId);
    List<Session> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseAndStatusOrderByCreatedAtDesc(String title, String desc, String status);
}
