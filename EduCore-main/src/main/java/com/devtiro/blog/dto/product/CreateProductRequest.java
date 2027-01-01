package com.devtiro.blog.dto.product;

import com.devtiro.blog.enums.AvailabilityStatus;
import com.devtiro.blog.enums.PricingMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record CreateProductRequest(
        @NotBlank @Size(max = 200)
        String titleEn,

        @NotBlank @Size(max = 200)
        String titleAr,

        @NotBlank @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$")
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

        @NotNull @Positive
        Long categoryId,

        @NotNull
        AvailabilityStatus availabilityStatus,

        @NotNull
        PricingMode pricingMode,

        @DecimalMin(value = "0.01")
        BigDecimal fixedPrice,

        @DecimalMin(value = "0.01")
        BigDecimal estimatedMinPrice,

        @DecimalMin(value = "0.01")
        BigDecimal estimatedMaxPrice,

        @NotBlank @Size(max = 10)
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency,

        @Positive
        Integer estimatedLeadTimeDays,

        @NotNull
        Boolean published,

        @Valid
        List<CreateProductImageRequest> images,

        @Valid
        List<CreateProductOptionRequest> options
) {
}
