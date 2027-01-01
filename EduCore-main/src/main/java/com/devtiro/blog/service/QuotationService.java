package com.devtiro.blog.service;

import com.devtiro.blog.dto.quotation.CreateQuotationRequest;
import com.devtiro.blog.dto.quotation.QuotationResponse;
import com.devtiro.blog.dto.quotation.UpdateQuotationRequest;

import java.util.List;

public interface QuotationService {
    QuotationResponse create(Long requestId, CreateQuotationRequest request);
    QuotationResponse update(Long id, UpdateQuotationRequest request);
    QuotationResponse getById(Long id);
    List<QuotationResponse> getByRequest(Long requestId);
}
