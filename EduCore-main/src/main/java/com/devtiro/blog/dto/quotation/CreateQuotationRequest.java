package com.devtiro.blog.dto.quotation;

import com.devtiro.blog.enums.QuotationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateQuotationRequest(
        @NotBlank @Size(max = 100)
        String quotationNumber,

        @NotNull
        QuotationStatus status,

        @Future
        LocalDate validUntil,

        @NotBlank @Pattern(regexp = "^[A-Z]{3}$")
        String currency,

        @Size(max = 5000)
        String termsEn,

        @Size(max = 5000)
        String termsAr,

        @DecimalMin(value = "0.00")
        BigDecimal designFee,

        @NotEmpty
        @Valid
        List<CreateQuotationItemRequest> items
) {
}
