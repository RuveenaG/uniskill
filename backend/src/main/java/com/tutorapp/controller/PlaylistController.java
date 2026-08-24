package com.tutorapp.controller;

import com.tutorapp.model.Lesson;
import com.tutorapp.model.Playlist;
import com.tutorapp.model.PlaylistItem;
import com.tutorapp.model.User;
import com.tutorapp.repository.LessonRepository;
import com.tutorapp.repository.PlaylistItemRepository;
import com.tutorapp.repository.PlaylistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    @Autowired
    private PlaylistRepository playlistRepository;

    @Autowired
    private PlaylistItemRepository playlistItemRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @GetMapping
    public List<Playlist> myPlaylists(@RequestAttribute("currentUser") User user) {
        return playlistRepository.findByTutorIdOrderByCreatedAtDesc(user.getId());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Playlist playlist, @RequestAttribute("currentUser") User user) {
        if (!"TUTOR".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).body("Only tutors can create playlists");
        }
        playlist.setTutor(user);
        return ResponseEntity.ok(playlistRepository.save(playlist));
    }

    @GetMapping("/{id}/items")
    public List<PlaylistItem> items(@PathVariable Long id) {
        return playlistItemRepository.findByPlaylistIdOrderByItemOrderAsc(id);
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<?> addItem(@PathVariable Long id, @RequestBody PlaylistItem item, @RequestAttribute("currentUser") User user) {
        Playlist playlist = playlistRepository.findById(id).orElse(null);
        if (playlist == null) return ResponseEntity.notFound().build();
        if (!playlist.getTutor().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        Lesson lesson = lessonRepository.findById(item.getLesson().getId()).orElse(null);
        if (lesson == null) return ResponseEntity.badRequest().body("Lesson not found");
        item.setPlaylist(playlist);
        item.setLesson(lesson);
        return ResponseEntity.ok(playlistItemRepository.save(item));
    }
}
