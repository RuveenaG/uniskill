package com.tutorapp.controller;

import com.tutorapp.model.TutorProfile;
import com.tutorapp.repository.TutorProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tutors")
public class TutorController {

    @Autowired
    private TutorProfileRepository tutorProfileRepository;

    @GetMapping
    public List<TutorProfile> getAllTutors() {
        return tutorProfileRepository.findAllByOrderByIdDesc().stream()
                .filter(profile -> profile.getUser() != null)
                .filter(profile -> "TUTOR".equalsIgnoreCase(profile.getUser().getRole()))
                .filter(profile -> profile.getUser().getStatus() == null || "ACTIVE".equalsIgnoreCase(profile.getUser().getStatus()))
                .collect(Collectors.toList());
    }
}