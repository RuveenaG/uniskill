package com.tutorapp.controller;

import com.tutorapp.model.*;
import com.tutorapp.repository.*;
import com.tutorapp.service.ZoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/session-bookings")
public class BookingSessionController {

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private BookingSessionRepository bookingRepository;

    @Autowired
    private PaymentSlipRepository slipRepository;

    @Autowired
    private ChatThreadRepository chatThreadRepository;

    @Autowired
    private MeetingRepository meetingRepository;

    @Autowired
    private ZoomService zoomService;

    private final Path uploadDir = Paths.get(System.getProperty("user.dir"), "backend", "uploads");

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingSession payload, @RequestAttribute("currentUser") User user) {
        if (user == null) return ResponseEntity.status(401).body("Unauthorized");
        Long sessionId = payload.getSession() != null ? payload.getSession().getId() : null;
        if (sessionId == null) return ResponseEntity.badRequest().body("Missing session id");
        Session session = sessionRepository.findById(sessionId).orElse(null);
        if (session == null) return ResponseEntity.badRequest().body("Session not found");
        BookingSession b = new BookingSession();
        b.setSession(session);
        b.setStudent(user);
        b.setTutor(session.getTutor());
        b.setStatus("pending_payment");
        return ResponseEntity.ok(bookingRepository.save(b));
    }

    @PostMapping(path = "/{id}/upload-slip", consumes = {"multipart/form-data"})
    public ResponseEntity<?> uploadSlip(@PathVariable Long id, @RequestParam("file") MultipartFile file, @RequestAttribute("currentUser") User user) throws IOException {
        BookingSession booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) return ResponseEntity.notFound().build();
        if (!booking.getStudent().getId().equals(user.getId())) return ResponseEntity.status(403).body("Only the booking student can upload a slip");

        if (!Files.exists(uploadDir)) Files.createDirectories(uploadDir);
        String filename = StringUtils.cleanPath(file.getOriginalFilename());
        Path dest = uploadDir.resolve(System.currentTimeMillis() + "_" + filename);
        Files.copy(file.getInputStream(), dest);

        PaymentSlip slip = new PaymentSlip();
        slip.setBooking(booking);
        slip.setUploadedFile(dest.toString());
        slip.setReviewStatus("PENDING");
        slipRepository.save(slip);

        booking.setStatus("pending_approval");
        bookingRepository.save(booking);
        return ResponseEntity.ok(slip);
    }

    @PostMapping(path = "/{id}/review-slip")
    public ResponseEntity<?> reviewSlip(@PathVariable Long id, @RequestParam("slipId") Long slipId, @RequestParam("action") String action, @RequestAttribute("currentUser") User user) {
        // action = APPROVE or REJECT
        BookingSession booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) return ResponseEntity.notFound().build();
        if (!booking.getTutor().getId().equals(user.getId())) return ResponseEntity.status(403).body("Only the tutor can review slips");

        PaymentSlip slip = slipRepository.findById(slipId).orElse(null);
        if (slip == null || !slip.getBooking().getId().equals(booking.getId())) return ResponseEntity.badRequest().body("Slip not found for this booking");

        if ("APPROVE".equalsIgnoreCase(action)) {
            slip.setReviewStatus("APPROVED");
            slip.setReviewedBy(user);
            slipRepository.save(slip);
            booking.setStatus("confirmed");
            bookingRepository.save(booking);

            // create chat thread if missing
            chatThreadRepository.findByBookingId(booking.getId()).orElseGet(() -> {
                ChatThread thread = new ChatThread();
                thread.setBooking(booking);
                thread.setStudent(booking.getStudent());
                thread.setTutor(booking.getTutor());
                return chatThreadRepository.save(thread);
            });

            // create meeting via ZoomService (placeholder)
            String meetingLink = zoomService.createMeetingForBooking(booking);
            Meeting meeting = new Meeting();
            meeting.setBooking(booking);
            meeting.setVideoProvider("ZOOM");
            meeting.setMeetingLink(meetingLink);
            meetingRepository.save(meeting);

            return ResponseEntity.ok(slip);
        } else {
            slip.setReviewStatus("REJECTED");
            slip.setReviewedBy(user);
            slipRepository.save(slip);
            booking.setStatus("rejected");
            bookingRepository.save(booking);
            return ResponseEntity.ok(slip);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBooking(@PathVariable Long id, @RequestAttribute("currentUser") User user) {
        BookingSession booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) return ResponseEntity.notFound().build();
        // Only student, tutor, or admin can view
        if (!booking.getStudent().getId().equals(user.getId()) && !booking.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        return ResponseEntity.ok(booking);
    }

    @GetMapping("/{id}/slips")
    public ResponseEntity<?> getSlips(@PathVariable Long id, @RequestAttribute("currentUser") User user) {
        BookingSession booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) return ResponseEntity.notFound().build();
        // Only student, tutor or admin can view slips
        if (!booking.getStudent().getId().equals(user.getId()) && !booking.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        return ResponseEntity.ok(slipRepository.findByBookingIdOrderByUploadedAtDesc(id));
    }

    @GetMapping("/{id}/meeting")
    public ResponseEntity<?> getMeeting(@PathVariable Long id, @RequestAttribute("currentUser") User user) {
        BookingSession booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) return ResponseEntity.notFound().build();
        if (!booking.getStudent().getId().equals(user.getId()) && !booking.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        return ResponseEntity.ok(meetingRepository.findByBookingId(id).orElse(null));
    }

    @GetMapping("/student/me")
    public ResponseEntity<?> myBookings(@RequestAttribute("currentUser") User user) {
        if (user == null) return ResponseEntity.status(401).body("Unauthorized");
        List<BookingSession> list = bookingRepository.findByStudentIdOrderByCreatedAtDesc(user.getId());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/tutor/me")
    public ResponseEntity<?> tutorBookings(@RequestAttribute("currentUser") User user) {
        if (user == null) return ResponseEntity.status(401).body("Unauthorized");
        List<BookingSession> list = bookingRepository.findByTutorIdOrderByCreatedAtDesc(user.getId());
        return ResponseEntity.ok(list);
    }
}
