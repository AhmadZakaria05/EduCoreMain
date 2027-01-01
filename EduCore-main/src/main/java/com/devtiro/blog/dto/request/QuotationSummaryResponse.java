package com.devtiro.blog.dto.request;

import com.devtiro.blog.enums.QuotationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record QuotationSummaryResponse(
        Long id,
        String quotationNumber,
        QuotationStatus status,
        BigDecimal total,
        String currency,
        LocalDate validUntil,
        LocalDateTime createdAt
) {
}
