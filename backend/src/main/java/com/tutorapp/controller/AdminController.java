package com.tutorapp.controller;

import com.tutorapp.model.User;
import com.tutorapp.repository.UserRepository;
import com.tutorapp.repository.ListingRepository;
import com.tutorapp.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ListingRepository listingRepository;
    
    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestAttribute("currentUser") User user) {
        if (!"ADMIN".equals(user.getRole())) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(userRepository.findAll());
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, String> request, @RequestAttribute("currentUser") User user) {
        if (!"ADMIN".equals(user.getRole())) return ResponseEntity.status(403).build();
        return userRepository.findById(id).map(u -> {
            u.setStatus(request.get("status"));
            return ResponseEntity.ok(userRepository.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/bookings")
    public ResponseEntity<?> getAllBookings(@RequestAttribute("currentUser") User user) {
        if (!"ADMIN".equals(user.getRole())) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(bookingRepository.findAll());
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats(@RequestAttribute("currentUser") User user) {
        if (!"ADMIN".equals(user.getRole())) return ResponseEntity.status(403).build();
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalListings", listingRepository.count());
        stats.put("totalBookings", bookingRepository.count());
        return ResponseEntity.ok(stats);
    }
}
