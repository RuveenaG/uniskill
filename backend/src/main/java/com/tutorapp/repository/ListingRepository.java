package com.tutorapp.repository;

import com.tutorapp.model.Listing;
import com.tutorapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long> {
    List<Listing> findByTutor(User tutor);
    List<Listing> findByTutorId(Long tutorId);
    List<Listing> findByCategoryId(Long categoryId);
    List<Listing> findByAvailabilityTrue();
    List<Listing> findBySubjectContainingIgnoreCaseOrTitleContainingIgnoreCase(String subject, String title);

    @org.springframework.data.jpa.repository.Query("SELECT l FROM Listing l WHERE (SELECT AVG(r.rating) FROM Review r WHERE r.tutor = l.tutor) >= :minRating")
    List<Listing> findByMinRating(Double minRating);
}
