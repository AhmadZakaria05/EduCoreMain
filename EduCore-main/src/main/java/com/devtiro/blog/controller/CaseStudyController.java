package com.devtiro.blog.controller;

import com.devtiro.blog.dto.caseStudy.CaseStudyRequest;
import com.devtiro.blog.dto.caseStudy.CaseStudyResponse;
import com.devtiro.blog.service.CaseStudyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CaseStudyController {
    private final CaseStudyService caseStudies;

    public CaseStudyController(CaseStudyService caseStudies) {
        this.caseStudies = caseStudies;
    }

    @GetMapping("/api/case-studies")
    public List<CaseStudyResponse> getPublished() {
        return caseStudies.getPublished();
    }

    @GetMapping("/api/case-studies/{id}")
    public CaseStudyResponse getPublishedById(@PathVariable Long id) {
        return caseStudies.getById(id, true);
    }

    @GetMapping("/api/admin/case-studies")
    public List<CaseStudyResponse> getAll() {
        return caseStudies.getAll();
    }

    @PostMapping("/api/admin/case-studies")
    public ResponseEntity<CaseStudyResponse> create(@Valid @RequestBody CaseStudyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(caseStudies.create(request));
    }

    @PutMapping("/api/admin/case-studies/{id}")
    public CaseStudyResponse update(@PathVariable Long id, @Valid @RequestBody CaseStudyRequest request) {
        return caseStudies.update(id, request);
    }

    @DeleteMapping("/api/admin/case-studies/{id}")
    public ResponseEntity<Void> hide(@PathVariable Long id) {
        caseStudies.hide(id);
        return ResponseEntity.noContent().build();
    }
}
