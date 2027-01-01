package com.devtiro.blog.dto.quotation;

import com.devtiro.blog.enums.QuotationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record QuotationResponse(
        Long id,
        Long requestId,
        String requestReferenceNumber,
        String quotationNumber,
        QuotationStatus status,
        LocalDate validUntil,
        BigDecimal designFee,
        BigDecimal subtotal,
        BigDecimal total,
        String currency,
        String termsEn,
        String termsAr,
        String pdfFilePath,
        List<QuotationItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
