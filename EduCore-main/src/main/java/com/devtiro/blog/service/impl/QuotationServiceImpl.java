package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.quotation.*;
import com.devtiro.blog.entity.*;
import com.devtiro.blog.repository.*;
import com.devtiro.blog.service.QuotationService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class QuotationServiceImpl implements QuotationService {
    private final QuotationRepository quotations;
    private final QuotationItemRepository items;
    private final CustomerRequestRepository requests;
    private final ServiceMapper mapper;

    public QuotationServiceImpl(QuotationRepository quotations, QuotationItemRepository items,
                                CustomerRequestRepository requests, ServiceMapper mapper) {
        this.quotations = quotations;
        this.items = items;
        this.requests = requests;
        this.mapper = mapper;
    }

    @Override
    public QuotationResponse create(Long requestId, CreateQuotationRequest request) {
        if (quotations.findByQuotationNumber(request.quotationNumber()).isPresent())
            throw new IllegalArgumentException("Quotation number already exists");
        CustomerRequest parent = requests.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("Request not found: " + requestId));
        Quotation q = new Quotation();
        q.setRequest(parent); q.setQuotationNumber(request.quotationNumber()); q.setStatus(request.status());
        q.setValidUntil(request.validUntil()); q.setCurrency(request.currency());
        q.setTermsEn(request.termsEn()); q.setTermsAr(request.termsAr()); q.setDesignFee(zero(request.designFee()));
        q = quotations.save(q);
        saveItems(q, request.items());
        recalculate(q);
        return response(quotations.save(q));
    }

    @Override
    public QuotationResponse update(Long id, UpdateQuotationRequest request) {
        Quotation q = find(id);
        if (request.status() != null) q.setStatus(request.status());
        if (request.validUntil() != null) q.setValidUntil(request.validUntil());
        if (request.currency() != null) q.setCurrency(request.currency());
        if (request.termsEn() != null) q.setTermsEn(request.termsEn());
        if (request.termsAr() != null) q.setTermsAr(request.termsAr());
        if (request.designFee() != null) q.setDesignFee(request.designFee());
        if (request.items() != null) {
            items.deleteAll(items.findByQuotationIdOrderByIdAsc(id));
            saveItems(q, request.items());
        }
        recalculate(q);
        return response(quotations.save(q));
    }

    @Override
    @Transactional(readOnly = true)
    public QuotationResponse getById(Long id) {
        return response(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuotationResponse> getByRequest(Long requestId) {
        if (!requests.existsById(requestId)) throw new EntityNotFoundException("Request not found: " + requestId);
        return quotations.findByRequestIdOrderByCreatedAtDesc(requestId).stream().map(this::response).toList();
    }

    private Quotation find(Long id) {
        return quotations.findById(id).orElseThrow(() -> new EntityNotFoundException("Quotation not found: " + id));
    }

    private void saveItems(Quotation q, List<CreateQuotationItemRequest> requests) {
        for (CreateQuotationItemRequest input : requests) {
            QuotationItem item = new QuotationItem();
            item.setQuotation(q); item.setDescriptionEn(input.descriptionEn());
            item.setDescriptionAr(input.descriptionAr()); item.setQuantity(input.quantity());
            item.setUnitPrice(input.unitPrice());
            item.setLineTotal(input.unitPrice().multiply(BigDecimal.valueOf(input.quantity())));
            items.save(item);
        }
    }

    private void recalculate(Quotation q) {
        BigDecimal subtotal = items.findByQuotationIdOrderByIdAsc(q.getId()).stream()
                .map(QuotationItem::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        q.setSubtotal(subtotal);
        q.setTotal(subtotal.add(zero(q.getDesignFee())));
    }

    private BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private QuotationResponse response(Quotation q) {
        return mapper.quotation(q, items.findByQuotationIdOrderByIdAsc(q.getId()));
    }
}
