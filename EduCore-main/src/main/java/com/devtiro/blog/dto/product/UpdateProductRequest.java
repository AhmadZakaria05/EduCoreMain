package com.devtiro.blog.dto.product;

import com.devtiro.blog.enums.AvailabilityStatus;
import com.devtiro.blog.enums.PricingMode;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateProductRequest(
        @Size(max = 200)
        String titleEn,

        @Size(max = 200)
        String titleAr,

        @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$")
        @Size(max = 220)
        String slug,

        @Size(max = 5000)
        String descriptionEn,

        @Size(max = 5000)
        String descriptionAr,

        @Size(max = 5000)
        String specificationsEn,

        @Size(max = 5000)
        String specificationsAr,

        @Positive
        Long categoryId,

        AvailabilityStatus availabilityStatus,

        PricingMode pricingMode,

        @DecimalMin(value = "0.01")
        BigDecimal fixedPrice,

        @DecimalMin(value = "0.01")
        BigDecimal estimatedMinPrice,

        @DecimalMin(value = "0.01")
        BigDecimal estimatedMaxPrice,

        @Size(max = 10)
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency,

        @Positive
        Integer estimatedLeadTimeDays,

        Boolean published,

        Boolean deleted
) {
}
