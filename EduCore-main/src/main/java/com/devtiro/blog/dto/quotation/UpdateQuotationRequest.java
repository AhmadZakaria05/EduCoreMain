package com.devtiro.blog.dto.quotation;

import com.devtiro.blog.enums.QuotationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record UpdateQuotationRequest(
        QuotationStatus status,

        @Future
        LocalDate validUntil,

        @Pattern(regexp = "^[A-Z]{3}$")
        String currency,

        @Size(max = 5000)
        String termsEn,

        @Size(max = 5000)
        String termsAr,

        @DecimalMin(value = "0.00")
        BigDecimal designFee,

        @Valid
        List<CreateQuotationItemRequest> items
) {
}
