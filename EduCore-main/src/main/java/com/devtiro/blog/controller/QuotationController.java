package com.devtiro.blog.controller;

import com.devtiro.blog.dto.quotation.CreateQuotationRequest;
import com.devtiro.blog.dto.quotation.QuotationResponse;
import com.devtiro.blog.dto.quotation.UpdateQuotationRequest;
import com.devtiro.blog.service.QuotationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class QuotationController {
    private final QuotationService quotations;

    public QuotationController(QuotationService quotations) {
        this.quotations = quotations;
    }

    @PostMapping("/api/admin/requests/{requestId}/quotations")
    public ResponseEntity<QuotationResponse> create(@PathVariable Long requestId,
                                                    @Valid @RequestBody CreateQuotationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(quotations.create(requestId, request));
    }

    @GetMapping("/api/admin/requests/{requestId}/quotations")
    public List<QuotationResponse> getByRequest(@PathVariable Long requestId) {
        return quotations.getByRequest(requestId);
    }

    @GetMapping("/api/admin/quotations/{id}")
    public QuotationResponse getById(@PathVariable Long id) {
        return quotations.getById(id);
    }

    @PutMapping("/api/admin/quotations/{id}")
    public QuotationResponse update(@PathVariable Long id,
                                    @Valid @RequestBody UpdateQuotationRequest request) {
        return quotations.update(id, request);
    }
}
