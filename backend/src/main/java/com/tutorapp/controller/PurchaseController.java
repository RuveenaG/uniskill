package com.tutorapp.controller;

import com.tutorapp.model.Purchase;
import com.tutorapp.model.User;
import com.tutorapp.model.Video;
import com.tutorapp.repository.PurchaseRepository;
import com.tutorapp.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private VideoRepository videoRepository;

    @PostMapping
    public ResponseEntity<?> purchaseVideo(@RequestBody Purchase payload, @RequestAttribute("currentUser") User user) {
        if (user == null) return ResponseEntity.status(401).body("Unauthorized");
        Long videoId = payload.getVideo() != null ? payload.getVideo().getId() : null;
        if (videoId == null) return ResponseEntity.badRequest().body("Missing video id");
        Video video = videoRepository.findById(videoId).orElse(null);
        if (video == null) return ResponseEntity.badRequest().body("Video not found");
        // For demo: no payment integration — just create a purchase record. Integrate payment provider in production.
        Purchase p = new Purchase();
        p.setUser(user);
        p.setVideo(video);
        return ResponseEntity.ok(purchaseRepository.save(p));
    }

    @GetMapping("/me")
    public ResponseEntity<?> myPurchases(@RequestAttribute("currentUser") User user) {
        if (user == null) return ResponseEntity.status(401).body("Unauthorized");
        return ResponseEntity.ok(purchaseRepository.findByUserId(user.getId()));
    }
}
