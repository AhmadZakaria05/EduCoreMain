package com.devtiro.blog.dto.quotation;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateQuotationItemRequest(
        @NotBlank @Size(max = 300)
        String descriptionEn,

        @NotBlank @Size(max = 300)
        String descriptionAr,

        @Positive
        int quantity,

        @DecimalMin(value = "0.01")
        BigDecimal unitPrice
) {
}
