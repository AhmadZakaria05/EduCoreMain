package com.devtiro.blog.controller;

import com.devtiro.blog.dto.cms.FaqRequest;
import com.devtiro.blog.dto.cms.FaqResponse;
import com.devtiro.blog.service.FaqService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class FaqController {
    private final FaqService faqs;

    public FaqController(FaqService faqs) {
        this.faqs = faqs;
    }

    @GetMapping("/api/faqs")
    public List<FaqResponse> getPublished() {
        return faqs.getPublished();
    }

    @GetMapping("/api/admin/faqs")
    public List<FaqResponse> getAll() {
        return faqs.getAll();
    }

    @PostMapping("/api/admin/faqs")
    public ResponseEntity<FaqResponse> create(@Valid @RequestBody FaqRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(faqs.create(request));
    }

    @PutMapping("/api/admin/faqs/{id}")
    public FaqResponse update(@PathVariable Long id, @Valid @RequestBody FaqRequest request) {
        return faqs.update(id, request);
    }

    @DeleteMapping("/api/admin/faqs/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        faqs.delete(id);
        return ResponseEntity.noContent().build();
    }
}
