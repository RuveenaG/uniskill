package com.tutorapp.repository;

import com.tutorapp.model.Lesson;
import com.tutorapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByTutorIdAndPublishedTrueOrderByCreatedAtDesc(Long tutorId);
    List<Lesson> findByPublishedTrueOrderByCreatedAtDesc();
    List<Lesson> findByPublishedTrueAndSubjectContainingIgnoreCaseOrPublishedTrueAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(
            String subject,
            String title);
    List<Lesson> findByPublishedTrueAndSubjectContainingIgnoreCaseOrderByCreatedAtDesc(String subject);
    List<Lesson> findByPublishedTrueAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);
    List<Lesson> findByTutor(User tutor);
}