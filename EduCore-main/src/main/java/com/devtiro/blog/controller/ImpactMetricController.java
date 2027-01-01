package com.devtiro.blog.controller;

import com.devtiro.blog.dto.impact.ImpactMetricRequest;
import com.devtiro.blog.dto.impact.ImpactMetricResponse;
import com.devtiro.blog.service.ImpactMetricService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ImpactMetricController {
    private final ImpactMetricService metrics;

    public ImpactMetricController(ImpactMetricService metrics) {
        this.metrics = metrics;
    }

    @GetMapping("/api/impact-metrics")
    public List<ImpactMetricResponse> getApproved(@RequestParam(required = false) Long caseStudyId) {
        return caseStudyId == null ? metrics.getApproved() : metrics.getByCaseStudy(caseStudyId, false);
    }

    @GetMapping("/api/admin/case-studies/{caseStudyId}/impact-metrics")
    public List<ImpactMetricResponse> getByCaseStudyForAdmin(@PathVariable Long caseStudyId) {
        return metrics.getByCaseStudy(caseStudyId, true);
    }

    @PostMapping("/api/admin/impact-metrics")
    public ResponseEntity<ImpactMetricResponse> create(@Valid @RequestBody ImpactMetricRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(metrics.create(request));
    }

    @PutMapping("/api/admin/impact-metrics/{id}")
    public ImpactMetricResponse update(@PathVariable Long id, @Valid @RequestBody ImpactMetricRequest request) {
        return metrics.update(id, request);
    }
}
