package com.devtiro.blog.dto.product;

import com.devtiro.blog.enums.OptionType;

import java.math.BigDecimal;

public record ProductOptionResponse(
        Long id,
        String nameEn,
        String nameAr,
        OptionType type,
        String allowedValuesJson,
        BigDecimal priceDelta,
        BigDecimal priceMultiplier,
        boolean required,
        int displayOrder
) {
}
