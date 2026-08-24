package com.tutorapp.controller;

import com.tutorapp.model.Listing;
import com.tutorapp.model.Review;
import com.tutorapp.model.User;
import com.tutorapp.repository.BookingRepository;
import com.tutorapp.repository.ListingRepository;
import com.tutorapp.repository.ReviewRepository;
import com.tutorapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ListingRepository listingRepository;

    @GetMapping
    public List<Review> getByTutor(@RequestParam Long tutorId) {
        return userRepository.findById(tutorId)
                .map(reviewRepository::findByTutor)
                .orElse(List.of());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Review review, @RequestAttribute("currentUser") User user) {
        if (!"STUDENT".equals(user.getRole())) {
            return ResponseEntity.status(403).body("Only students can leave reviews");
        }

        if (review.getTutor() == null || review.getTutor().getId() == null) {
            return ResponseEntity.badRequest().body("Tutor ID is required");
        }

        if (review.getListing() == null || review.getListing().getId() == null) {
            return ResponseEntity.badRequest().body("Listing ID is required");
        }

        User tutor = userRepository.findById(review.getTutor().getId()).orElse(null);
        if (tutor == null) {
            return ResponseEntity.notFound().build();
        }

        Listing listing = listingRepository.findById(review.getListing().getId()).orElse(null);
        if (listing == null) {
            return ResponseEntity.badRequest().body("Invalid listing ID");
        }

        // Check if student has a COMPLETED booking with this tutor
        boolean hasCompletedBooking = bookingRepository.existsByStudentAndListingTutorAndStatus(user, tutor, "COMPLETED");
        if (!hasCompletedBooking) {
            return ResponseEntity.status(403).body("You can only review tutors you have completed a session with.");
        }

        review.setStudent(user);
        review.setTutor(tutor);
        review.setListing(listing);
        return ResponseEntity.ok(reviewRepository.save(review));
    }
}
