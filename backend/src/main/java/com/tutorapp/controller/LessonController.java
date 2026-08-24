package com.tutorapp.controller;

import com.tutorapp.model.Lesson;
import com.tutorapp.model.User;
import com.tutorapp.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    @Autowired
    private LessonRepository lessonRepository;

    @GetMapping
    public List<Lesson> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) Long tutorId) {
        if (tutorId != null) {
            return lessonRepository.findByTutorIdAndPublishedTrueOrderByCreatedAtDesc(tutorId);
        }
        if (subject != null && !subject.isEmpty()) {
            return lessonRepository.findByPublishedTrueAndSubjectContainingIgnoreCaseOrderByCreatedAtDesc(subject);
        }
        if (search != null && !search.isEmpty()) {
            return lessonRepository.findByPublishedTrueAndSubjectContainingIgnoreCaseOrPublishedTrueAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(search, search);
        }
        return lessonRepository.findByPublishedTrueOrderByCreatedAtDesc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lesson> getById(@PathVariable Long id) {
        return lessonRepository.findById(id)
                .filter(lesson -> Boolean.TRUE.equals(lesson.getPublished()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Lesson lesson, @RequestAttribute("currentUser") User user) {
        lesson.setTutor(user);
        lesson.setPublished(true);
        return ResponseEntity.ok(lessonRepository.save(lesson));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Lesson lessonDetails, @RequestAttribute("currentUser") User user) {
        return lessonRepository.findById(id).map(lesson -> {
            if (!lesson.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
                return ResponseEntity.status(403).body("Access Denied: You do not have permission to modify this lesson.");
            }
            lesson.setTitle(lessonDetails.getTitle());
            lesson.setSubject(lessonDetails.getSubject());
            lesson.setSummary(lessonDetails.getSummary());
            lesson.setContent(lessonDetails.getContent());
            lesson.setResourceUrl(lessonDetails.getResourceUrl());
            return ResponseEntity.ok(lessonRepository.save(lesson));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, @RequestAttribute("currentUser") User user) {
        return lessonRepository.findById(id).map(lesson -> {
            if (!lesson.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
                return ResponseEntity.status(403).body("Unauthorized");
            }
            lessonRepository.delete(lesson);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}