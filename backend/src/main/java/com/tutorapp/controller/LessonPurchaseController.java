package com.tutorapp.controller;

import com.tutorapp.model.Lesson;
import com.tutorapp.model.LessonPaymentSlip;
import com.tutorapp.model.LessonPurchase;
import com.tutorapp.model.User;
import com.tutorapp.repository.LessonPaymentSlipRepository;
import com.tutorapp.repository.LessonPurchaseRepository;
import com.tutorapp.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/lesson-purchases")
public class LessonPurchaseController {

    @Autowired
    private LessonPurchaseRepository lessonPurchaseRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private LessonPaymentSlipRepository lessonPaymentSlipRepository;

    private final Path uploadDir = Paths.get(System.getProperty("user.dir"), "backend", "uploads", "lesson-slips");

    @PostMapping
    public ResponseEntity<?> createPurchase(@RequestBody LessonPurchase payload, @RequestAttribute("currentUser") User user) {
        if (user == null) return ResponseEntity.status(401).body("Unauthorized");
        Lesson lesson = lessonRepository.findById(payload.getLesson().getId()).orElse(null);
        if (lesson == null) return ResponseEntity.badRequest().body("Lesson not found");
        if (!"paid".equalsIgnoreCase(lesson.getAccessType())) {
            return ResponseEntity.badRequest().body("Lesson is free; no purchase required");
        }
        LessonPurchase purchase = new LessonPurchase();
        purchase.setLesson(lesson);
        purchase.setStudent(user);
        purchase.setStatus("PENDING_PAYMENT");
        return ResponseEntity.ok(lessonPurchaseRepository.save(purchase));
    }

    @PostMapping("/{id}/upload-slip")
    public ResponseEntity<?> uploadSlip(@PathVariable Long id, @RequestParam("file") MultipartFile file, @RequestAttribute("currentUser") User user) throws IOException {
        LessonPurchase purchase = lessonPurchaseRepository.findById(id).orElse(null);
        if (purchase == null) return ResponseEntity.notFound().build();
        if (!purchase.getStudent().getId().equals(user.getId())) return ResponseEntity.status(403).body("Only the student can upload a slip");
        Files.createDirectories(uploadDir);
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path target = uploadDir.resolve(fileName);
        Files.copy(file.getInputStream(), target);

        LessonPaymentSlip slip = new LessonPaymentSlip();
        slip.setPurchase(purchase);
        slip.setUploadedFile(target.toString());
        slip.setReviewStatus("PENDING");
        lessonPaymentSlipRepository.save(slip);

        purchase.setStatus("PENDING_APPROVAL");
        lessonPurchaseRepository.save(purchase);
        return ResponseEntity.ok(slip);
    }

    @GetMapping("/{id}/slips")
    public ResponseEntity<?> slips(@PathVariable Long id, @RequestAttribute("currentUser") User user) {
        LessonPurchase purchase = lessonPurchaseRepository.findById(id).orElse(null);
        if (purchase == null) return ResponseEntity.notFound().build();
        if (!purchase.getStudent().getId().equals(user.getId()) && !purchase.getLesson().getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        return ResponseEntity.ok(lessonPaymentSlipRepository.findByPurchaseIdOrderByUploadedAtDesc(id));
    }

    @PostMapping("/{id}/review-slip")
    public ResponseEntity<?> reviewSlip(@PathVariable Long id, @RequestParam("slipId") Long slipId, @RequestParam("action") String action, @RequestAttribute("currentUser") User user) {
        LessonPurchase purchase = lessonPurchaseRepository.findById(id).orElse(null);
        if (purchase == null) return ResponseEntity.notFound().build();
        if (!purchase.getLesson().getTutor().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Only tutor can review");
        }
        LessonPaymentSlip slip = lessonPaymentSlipRepository.findById(slipId).orElse(null);
        if (slip == null || !slip.getPurchase().getId().equals(id)) {
            return ResponseEntity.badRequest().body("Slip not found for purchase");
        }
        if ("APPROVE".equalsIgnoreCase(action)) {
            slip.setReviewStatus("APPROVED");
            slip.setReviewedBy(user);
            lessonPaymentSlipRepository.save(slip);
            purchase.setStatus("APPROVED");
            lessonPurchaseRepository.save(purchase);
            return ResponseEntity.ok(slip);
        }
        slip.setReviewStatus("REJECTED");
        slip.setReviewedBy(user);
        lessonPaymentSlipRepository.save(slip);
        purchase.setStatus("REJECTED");
        lessonPurchaseRepository.save(purchase);
        return ResponseEntity.ok(slip);
    }

    @GetMapping("/me")
    public List<LessonPurchase> myPurchases(@RequestAttribute("currentUser") User user) {
        return lessonPurchaseRepository.findByStudentId(user.getId());
    }
}
