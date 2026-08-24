package com.tutorapp.repository;

import com.tutorapp.model.Review;
import com.tutorapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByTutor(User tutor);
}
