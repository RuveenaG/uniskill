package com.tutorapp.controller;

import com.tutorapp.model.User;
import com.tutorapp.model.Video;
import com.tutorapp.repository.SubscriptionRepository;
import com.tutorapp.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @GetMapping
    public List<Video> getAll(
            @RequestParam(required = false) Long tutorId,
            @RequestParam(required = false) Boolean subscribed,
            @RequestAttribute(name = "currentUser", required = false) User user
    ) {
        if (tutorId != null) {
            return videoRepository.findByTutorIdOrderByCreatedAtDesc(tutorId);
        }

        if (Boolean.TRUE.equals(subscribed)) {
            if (user == null) return List.of();
            final List<Long> tutorIds = subscriptionRepository.findByStudentId(user.getId()).stream()
                    .map(s -> s.getTutor().getId())
                    .collect(Collectors.toList());
            if (tutorIds.isEmpty()) return List.of();
            return videoRepository.findByTutorIdInOrderByCreatedAtDesc(tutorIds);
        }

        return videoRepository.findByPublishedTrueOrderByCreatedAtDesc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Video> getById(@PathVariable Long id) {
        return videoRepository.findById(id)
                .filter(Video::getPublished)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Video video, @RequestAttribute("currentUser") User user) {
        // Only tutors can create videos
        if (!"TUTOR".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).body("Only tutors can upload videos");
        }
        video.setTutor(user);
        return ResponseEntity.ok(videoRepository.save(video));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Video videoDetails, @RequestAttribute("currentUser") User user) {
        return videoRepository.findById(id).map(video -> {
            if (!video.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
                return ResponseEntity.status(403).body("Access Denied");
            }
            video.setTitle(videoDetails.getTitle());
            video.setDescription(videoDetails.getDescription());
            video.setVideoUrl(videoDetails.getVideoUrl());
            video.setPrice(videoDetails.getPrice());
            video.setPublished(videoDetails.getPublished());
            return ResponseEntity.ok(videoRepository.save(video));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, @RequestAttribute("currentUser") User user) {
        return videoRepository.findById(id).map(video -> {
            if (!video.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
                return ResponseEntity.status(403).body("Unauthorized");
            }
            videoRepository.delete(video);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
