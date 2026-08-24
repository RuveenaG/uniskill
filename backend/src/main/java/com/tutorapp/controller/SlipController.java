package com.tutorapp.controller;

import com.tutorapp.model.PaymentSlip;
import com.tutorapp.model.User;
import com.tutorapp.repository.PaymentSlipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api")
public class SlipController {

    @Autowired
    private PaymentSlipRepository paymentSlipRepository;

    @GetMapping("/slips/{id}")
    public ResponseEntity<byte[]> getSlip(@PathVariable Long id, @RequestAttribute("currentUser") User user) throws IOException {
        PaymentSlip slip = paymentSlipRepository.findById(id).orElse(null);
        if (slip == null) return ResponseEntity.notFound().build();

        var booking = slip.getBooking();
        if (!booking.getStudent().getId().equals(user.getId())
                && !booking.getTutor().getId().equals(user.getId())
                && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).build();
        }

        Path path = Paths.get(slip.getUploadedFile());
        byte[] data = Files.readAllBytes(path);
        String filename = path.getFileName().toString();
        String contentType = Files.probeContentType(path);
        if (contentType == null) contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;

        return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType)).header("Content-Disposition", "inline; filename=\"" + filename + "\"").body(data);
    }
}
