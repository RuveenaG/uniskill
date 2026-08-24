package com.tutorapp.repository;

import com.tutorapp.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByStudentId(Long studentId);
    boolean existsByStudentIdAndTutorId(Long studentId, Long tutorId);
    void deleteByStudentIdAndTutorId(Long studentId, Long tutorId);
}
