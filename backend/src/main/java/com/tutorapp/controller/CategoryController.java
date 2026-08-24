package com.tutorapp.controller;

import com.tutorapp.model.Category;
import com.tutorapp.model.User;
import com.tutorapp.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping
    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Category category, @RequestAttribute("currentUser") User user) {
        // Allow all logged in users to create categories to make it flexible
        return categoryRepository.findByName(category.getName())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok(categoryRepository.save(category)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, @RequestAttribute("currentUser") User user) {
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403).body("Only admins can manage categories");
        }
        categoryRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
