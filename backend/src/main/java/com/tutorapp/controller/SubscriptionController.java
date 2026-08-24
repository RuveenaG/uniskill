package com.tutorapp.controller;

import com.tutorapp.model.Subscription;
import com.tutorapp.model.User;
import com.tutorapp.repository.SubscriptionRepository;
import com.tutorapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public List<Subscription> listMySubscriptions(@RequestAttribute(name = "currentUser", required = false) User user) {
        if (user == null) return List.of();
        return subscriptionRepository.findByStudentId(user.getId());
    }

    @PostMapping
    public ResponseEntity<?> subscribe(@RequestBody Subscription payload, @RequestAttribute("currentUser") User user) {
        if (user == null) return ResponseEntity.status(401).body("Unauthorized");
        Long tutorId = payload.getTutor() != null ? payload.getTutor().getId() : null;
        if (tutorId == null) return ResponseEntity.badRequest().body("Missing tutor id");
        if (subscriptionRepository.existsByStudentIdAndTutorId(user.getId(), tutorId)) {
            return ResponseEntity.badRequest().body("Already subscribed");
        }
        User tutor = userRepository.findById(tutorId).orElse(null);
        if (tutor == null) return ResponseEntity.badRequest().body("Tutor not found");
        Subscription s = new Subscription();
        s.setStudent(user);
        s.setTutor(tutor);
        return ResponseEntity.ok(subscriptionRepository.save(s));
    }

    @DeleteMapping("/{tutorId}")
    public ResponseEntity<?> unsubscribe(@PathVariable Long tutorId, @RequestAttribute("currentUser") User user) {
        if (user == null) return ResponseEntity.status(401).body("Unauthorized");
        if (!subscriptionRepository.existsByStudentIdAndTutorId(user.getId(), tutorId)) {
            return ResponseEntity.notFound().build();
        }
        subscriptionRepository.deleteByStudentIdAndTutorId(user.getId(), tutorId);
        return ResponseEntity.ok().build();
    }
}
