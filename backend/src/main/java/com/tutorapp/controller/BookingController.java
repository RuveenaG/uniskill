package com.tutorapp.controller;

import com.tutorapp.model.Booking;
import com.tutorapp.model.Listing;
import com.tutorapp.model.User;
import com.tutorapp.repository.BookingRepository;
import com.tutorapp.repository.ListingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ListingRepository listingRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Long> request, @RequestAttribute("currentUser") User user) {
        Long listingId = request.get("listingId");
        Optional<Listing> listingOpt = listingRepository.findById(listingId);
        
        if (listingOpt.isEmpty()) return ResponseEntity.notFound().build();
        
        Booking booking = new Booking();
        booking.setStudent(user);
        booking.setListing(listingOpt.get());
        booking.setStatus("PENDING");
        
        return ResponseEntity.ok(bookingRepository.save(booking));
    }

    @GetMapping("/my")
    public List<Map<String, Object>> getMyBookings(@RequestAttribute("currentUser") User user) {
        List<Booking> bookings;
        if ("TUTOR".equalsIgnoreCase(user.getRole())) {
            bookings = bookingRepository.findByListingTutor(user);
        } else {
            bookings = bookingRepository.findByStudent(user);
        }
        return bookings.stream().map(this::mapBooking).collect(Collectors.toList());
    }

    private Map<String, Object> mapBooking(Booking b) {
        Map<String, Object> res = new HashMap<>();
        res.put("id", b.getId());
        res.put("status", b.getStatus());
        res.put("bookedAt", b.getBookedAt());
        res.put("listing", b.getListing());
        
        // Student Info (Hidden if not accepted by tutor)
        Map<String, Object> student = new HashMap<>();
        student.put("id", b.getStudent().getId());
        student.put("name", b.getStudent().getName());
        if ("ACCEPTED".equalsIgnoreCase(b.getStatus())) {
            student.put("email", b.getStudent().getEmail());
            student.put("mobileNumber", b.getStudent().getMobileNumber());
        }
        res.put("student", student);

        // Tutor Info (Hidden from student if not accepted)
        Map<String, Object> tutor = new HashMap<>();
        tutor.put("id", b.getListing().getTutor().getId());
        tutor.put("name", b.getListing().getTutor().getName());
        if ("ACCEPTED".equalsIgnoreCase(b.getStatus())) {
            tutor.put("email", b.getListing().getTutor().getEmail());
            tutor.put("mobileNumber", b.getListing().getTutor().getMobileNumber());
        }
        res.put("tutor", tutor);

        return res;
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> request, @RequestAttribute("currentUser") User user) {
        String status = request.get("status");
        return bookingRepository.findById(id).map(booking -> {
            // Only tutor of the listing or admin can change status
            if (!booking.getListing().getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
                return ResponseEntity.status(403).body("Unauthorized");
            }
            booking.setStatus(status);
            return ResponseEntity.ok(bookingRepository.save(booking));
        }).orElse(ResponseEntity.notFound().build());
    }
}
