package com.devtiro.blog.dto.product;

import com.devtiro.blog.enums.AvailabilityStatus;
import com.devtiro.blog.enums.PricingMode;

import java.math.BigDecimal;

public record ProductSummaryResponse(
        Long id,
        String titleEn,
        String titleAr,
        String slug,
        CategorySummaryResponse category,
        AvailabilityStatus availabilityStatus,
        PricingMode pricingMode,
        BigDecimal fixedPrice,
        BigDecimal estimatedMinPrice,
        BigDecimal estimatedMaxPrice,
        String currency,
        String primaryImageUrl,
        boolean primaryImageIsConceptualRender,
        boolean published
) {
}
