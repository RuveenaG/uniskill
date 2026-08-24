package com.tutorapp.repository;

import com.tutorapp.model.Video;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VideoRepository extends JpaRepository<Video, Long> {
    List<Video> findByTutorIdOrderByCreatedAtDesc(Long tutorId);
    List<Video> findByPublishedTrueOrderByCreatedAtDesc();
    List<Video> findByTutorIdInOrderByCreatedAtDesc(List<Long> tutorIds);
}
