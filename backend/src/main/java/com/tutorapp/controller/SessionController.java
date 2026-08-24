package com.tutorapp.controller;

import com.tutorapp.model.Session;
import com.tutorapp.repository.SessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    @Autowired
    private SessionRepository sessionRepository;

    @GetMapping
    public List<Session> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String type
    ) {
        if (search != null && !search.isEmpty()) {
            // Basic search against title/description
            return sessionRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseAndStatusOrderByCreatedAtDesc(search, search, "published");
        }
        // Further filtering can be added (categoryId, type, price range, rating)
        return sessionRepository.findByStatusOrderByCreatedAtDesc("published");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Session> getById(@PathVariable Long id) {
        return sessionRepository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Session session, @RequestAttribute("currentUser") com.tutorapp.model.User user) {
        if (!"TUTOR".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).body("Only tutors can create sessions");
        }
        session.setTutor(user);
        return ResponseEntity.ok(sessionRepository.save(session));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Session s, @RequestAttribute("currentUser") com.tutorapp.model.User user) {
        return sessionRepository.findById(id).map(session -> {
            if (!session.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
                return ResponseEntity.status(403).body("Access Denied");
            }
            session.setTitle(s.getTitle());
            session.setDescription(s.getDescription());
            session.setPrice(s.getPrice());
            session.setThumbnail(s.getThumbnail());
            session.setType(s.getType());
            session.setCategory(s.getCategory());
            session.setStatus(s.getStatus());
            return ResponseEntity.ok(sessionRepository.save(session));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, @RequestAttribute("currentUser") com.tutorapp.model.User user) {
        return sessionRepository.findById(id).map(session -> {
            if (!session.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
                return ResponseEntity.status(403).body("Unauthorized");
            }
            sessionRepository.delete(session);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
