package com.tutorapp.repository;

import com.tutorapp.model.Meeting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {
    Optional<Meeting> findByBookingId(Long bookingId);
}
