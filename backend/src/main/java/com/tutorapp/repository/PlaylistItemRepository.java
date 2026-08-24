package com.tutorapp.repository;

import com.tutorapp.model.PlaylistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlaylistItemRepository extends JpaRepository<PlaylistItem, Long> {
    List<PlaylistItem> findByPlaylistIdOrderByItemOrderAsc(Long playlistId);
}
