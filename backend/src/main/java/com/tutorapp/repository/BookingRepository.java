package com.tutorapp.repository;

import com.tutorapp.model.Booking;
import com.tutorapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByStudent(User student);
    List<Booking> findByListingTutor(User tutor);
    boolean existsByStudentAndListingTutorAndStatus(User student, User tutor, String status);
}
