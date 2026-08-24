package com.tutorapp.controller;

import com.tutorapp.model.Listing;
import com.tutorapp.model.User;
import com.tutorapp.repository.ListingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    @Autowired
    private ListingRepository listingRepository;

    @GetMapping
    public List<Listing> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean availableOnly,
            @RequestParam(required = false) Double minRating) {
        
        if (minRating != null) return listingRepository.findByMinRating(minRating);
        if (categoryId != null) return listingRepository.findByCategoryId(categoryId);
        if (Boolean.TRUE.equals(availableOnly)) return listingRepository.findByAvailabilityTrue();
        
        if (search != null && !search.isEmpty()) {
            return listingRepository.findBySubjectContainingIgnoreCaseOrTitleContainingIgnoreCase(search, search);
        }
        return listingRepository.findAll();
    }

    @GetMapping("/tutor/{tutorId}")
    public List<Listing> getByTutor(@PathVariable Long tutorId) {
        return listingRepository.findByTutorId(tutorId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Listing> getById(@PathVariable Long id) {
        return listingRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Listing listing, @RequestAttribute("currentUser") User user) {
        // Any user can create a listing (Student or Tutor)
        listing.setTutor(user);
        return ResponseEntity.ok(listingRepository.save(listing));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Listing listingDetails, @RequestAttribute("currentUser") User user) {
        return listingRepository.findById(id).map(listing -> {
            if (!listing.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
                return ResponseEntity.status(403).body("Access Denied: You do not have permission to modify this listing.");
            }
            listing.setTitle(listingDetails.getTitle());
            listing.setDescription(listingDetails.getDescription());
            listing.setSubject(listingDetails.getSubject());
            listing.setPrice(listingDetails.getPrice());
            return ResponseEntity.ok(listingRepository.save(listing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, @RequestAttribute("currentUser") User user) {
        return listingRepository.findById(id).map(listing -> {
            if (!listing.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
                return ResponseEntity.status(403).body("Unauthorized");
            }
            listingRepository.delete(listing);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
