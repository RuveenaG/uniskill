package com.tutorapp.controller;

import com.tutorapp.model.BookingSession;
import com.tutorapp.model.ChatMessage;
import com.tutorapp.model.ChatThread;
import com.tutorapp.model.User;
import com.tutorapp.repository.BookingSessionRepository;
import com.tutorapp.repository.ChatMessageRepository;
import com.tutorapp.repository.ChatThreadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatThreadRepository chatThreadRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private BookingSessionRepository bookingRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @GetMapping("/threads/{bookingId}/messages")
    public ResponseEntity<?> getMessages(@PathVariable Long bookingId, @RequestAttribute("currentUser") User user) {
        BookingSession booking = bookingRepository.findById(bookingId).orElse(null);
        if (booking == null) return ResponseEntity.notFound().build();
        if (!booking.getStudent().getId().equals(user.getId()) && !booking.getTutor().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        ChatThread thread = chatThreadRepository.findByBookingId(bookingId).orElse(null);
        if (thread == null) return ResponseEntity.ok(List.of());
        return ResponseEntity.ok(chatMessageRepository.findByThreadIdOrderBySentAtAsc(thread.getId()));
    }

    @PostMapping("/threads/{bookingId}/messages")
    public ResponseEntity<?> sendMessage(@PathVariable Long bookingId, @RequestBody Map<String, String> payload, @RequestAttribute("currentUser") User user) {
        BookingSession booking = bookingRepository.findById(bookingId).orElse(null);
        if (booking == null) return ResponseEntity.notFound().build();
        if (!booking.getStudent().getId().equals(user.getId()) && !booking.getTutor().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        if (!"confirmed".equalsIgnoreCase(booking.getStatus())) {
            return ResponseEntity.status(403).body("Chat is unlocked only after payment approval");
        }

        ChatThread thread = chatThreadRepository.findByBookingId(bookingId).orElseGet(() -> {
            ChatThread t = new ChatThread();
            t.setBooking(booking);
            t.setStudent(booking.getStudent());
            t.setTutor(booking.getTutor());
            return chatThreadRepository.save(t);
        });

        String text = payload.getOrDefault("messageText", payload.get("message"));
        if (text == null || text.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Empty message");
        }

        ChatMessage message = new ChatMessage();
        message.setThread(thread);
        message.setSender(user);
        message.setMessageText(text);
        message.setSentAt(LocalDateTime.now());
        ChatMessage saved = chatMessageRepository.save(message);

        Map<String, Object> messageEnvelope = new HashMap<>();
        messageEnvelope.put("threadId", thread.getId());
        messageEnvelope.put("senderId", user.getId());
        messageEnvelope.put("senderName", user.getName());
        messageEnvelope.put("messageText", saved.getMessageText());
        messageEnvelope.put("sentAt", saved.getSentAt());

        messagingTemplate.convertAndSend("/topic/chat/" + thread.getId(), messageEnvelope);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/threads/{bookingId}/create")
    public ResponseEntity<?> ensureThread(@PathVariable Long bookingId, @RequestAttribute("currentUser") User user) {
        BookingSession booking = bookingRepository.findById(bookingId).orElse(null);
        if (booking == null) return ResponseEntity.notFound().build();
        if (!booking.getStudent().getId().equals(user.getId()) && !booking.getTutor().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        if (!"confirmed".equalsIgnoreCase(booking.getStatus())) {
            return ResponseEntity.status(403).body("Chat is unlocked only after payment approval");
        }
        ChatThread thread = chatThreadRepository.findByBookingId(bookingId).orElseGet(() -> {
            ChatThread t = new ChatThread();
            t.setBooking(booking);
            t.setStudent(booking.getStudent());
            t.setTutor(booking.getTutor());
            return chatThreadRepository.save(t);
        });
        return ResponseEntity.ok(thread);
    }

    @MessageMapping("/chat.send")
    public void handleSocketMessage(@Payload Map<String, Object> payload) {
        Long bookingId = payload.get("bookingId") instanceof Number ? ((Number) payload.get("bookingId")).longValue() : Long.parseLong(String.valueOf(payload.get("bookingId")));
        String messageText = String.valueOf(payload.getOrDefault("messageText", ""));
        Long senderId = payload.get("senderId") instanceof Number ? ((Number) payload.get("senderId")).longValue() : Long.parseLong(String.valueOf(payload.get("senderId")));

        BookingSession booking = bookingRepository.findById(bookingId).orElse(null);
        if (booking == null || !"confirmed".equalsIgnoreCase(booking.getStatus())) {
            return;
        }

        User sender = booking.getStudent().getId().equals(senderId) ? booking.getStudent() : booking.getTutor();
        if (!booking.getTutor().getId().equals(senderId) && !booking.getStudent().getId().equals(senderId)) {
            return;
        }

        ChatThread thread = chatThreadRepository.findByBookingId(bookingId).orElseGet(() -> {
            ChatThread t = new ChatThread();
            t.setBooking(booking);
            t.setStudent(booking.getStudent());
            t.setTutor(booking.getTutor());
            return chatThreadRepository.save(t);
        });

        ChatMessage message = new ChatMessage();
        message.setThread(thread);
        message.setSender(sender);
        message.setMessageText(messageText);
        message.setSentAt(LocalDateTime.now());
        ChatMessage saved = chatMessageRepository.save(message);

        Map<String, Object> messageEnvelope = new HashMap<>();
        messageEnvelope.put("threadId", thread.getId());
        messageEnvelope.put("senderId", sender.getId());
        messageEnvelope.put("senderName", sender.getName());
        messageEnvelope.put("messageText", saved.getMessageText());
        messageEnvelope.put("sentAt", saved.getSentAt());

        messagingTemplate.convertAndSend("/topic/chat/" + thread.getId(), messageEnvelope);
    }
}
