package com.tutorapp.repository;

import com.tutorapp.model.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    Optional<Purchase> findByUserIdAndVideoId(Long userId, Long videoId);
    List<Purchase> findByUserId(Long userId);
}
