package com.tutorapp.repository;

import com.tutorapp.model.LessonPurchase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LessonPurchaseRepository extends JpaRepository<LessonPurchase, Long> {
    List<LessonPurchase> findByStudentId(Long studentId);
    Optional<LessonPurchase> findByLessonIdAndStudentId(Long lessonId, Long studentId);
}
