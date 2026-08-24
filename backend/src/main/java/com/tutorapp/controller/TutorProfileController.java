package com.tutorapp.controller;

import com.tutorapp.model.TutorProfile;
import com.tutorapp.model.User;
import com.tutorapp.repository.TutorProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tutor/profile")
public class TutorProfileController {

    @Autowired
    private TutorProfileRepository tutorProfileRepository;

    @GetMapping
    public ResponseEntity<TutorProfile> getMyProfile(@RequestAttribute("currentUser") User user) {
        return tutorProfileRepository.findByUser(user)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<TutorProfile> getByUserId(@PathVariable Long userId) {
        return tutorProfileRepository.findByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping
    public ResponseEntity<?> updateProfile(@RequestBody TutorProfile profileDetails, @RequestAttribute("currentUser") User user) {
        return tutorProfileRepository.findByUser(user).map(profile -> {
            profile.setBio(profileDetails.getBio());
            profile.setSubjects(profileDetails.getSubjects());
            profile.setHourlyRate(profileDetails.getHourlyRate());
            profile.setAvailability(profileDetails.getAvailability());
            return ResponseEntity.ok(tutorProfileRepository.save(profile));
        }).orElse(ResponseEntity.notFound().build());
    }
}
