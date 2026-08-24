package com.tutorapp.repository;

import com.tutorapp.model.TutorProfile;
import com.tutorapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {
    Optional<TutorProfile> findByUser(User user);
    Optional<TutorProfile> findByUserId(Long userId);
    java.util.List<TutorProfile> findAllByOrderByIdDesc();
}
