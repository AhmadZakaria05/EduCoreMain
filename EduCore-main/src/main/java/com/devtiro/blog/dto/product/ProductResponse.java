package com.devtiro.blog.dto.product;

import com.devtiro.blog.enums.AvailabilityStatus;
import com.devtiro.blog.enums.PricingMode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductResponse(
        Long id,
        String titleEn,
        String titleAr,
        String slug,
        String descriptionEn,
        String descriptionAr,
        String specificationsEn,
        String specificationsAr,
        CategorySummaryResponse category,
        AvailabilityStatus availabilityStatus,
        PricingMode pricingMode,
        BigDecimal fixedPrice,
        BigDecimal estimatedMinPrice,
        BigDecimal estimatedMaxPrice,
        String currency,
        Integer estimatedLeadTimeDays,
        boolean published,
        boolean deleted,
        List<ProductImageResponse> images,
        List<ProductOptionResponse> options,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
