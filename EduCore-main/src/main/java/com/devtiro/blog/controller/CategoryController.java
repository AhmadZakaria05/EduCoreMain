package com.devtiro.blog.controller;

import com.devtiro.blog.dto.category.CategoryRequest;
import com.devtiro.blog.dto.category.CategoryResponse;
import com.devtiro.blog.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CategoryController {
    private final CategoryService categories;

    public CategoryController(CategoryService categories) {
        this.categories = categories;
    }

    @GetMapping("/api/categories")
    public List<CategoryResponse> getActive() {
        return categories.getAllActive();
    }

    @GetMapping("/api/admin/categories/{id}")
    public CategoryResponse getById(@PathVariable Long id) {
        return categories.getById(id);
    }

    @PostMapping("/api/admin/categories")
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categories.create(request));
    }

    @PutMapping("/api/admin/categories/{id}")
    public CategoryResponse update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return categories.update(id, request);
    }

    @DeleteMapping("/api/admin/categories/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        categories.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
