package com.devtiro.blog.dto.product;

import com.devtiro.blog.enums.OptionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateProductOptionRequest(
        @Size(max = 150)
        String nameEn,

        @Size(max = 150)
        String nameAr,

        OptionType type,

        @Size(max = 5000)
        String allowedValuesJson,

        @DecimalMin(value = "0.00")
        BigDecimal priceDelta,

        @DecimalMin(value = "0.0001")
        BigDecimal priceMultiplier,

        Boolean required,

        @PositiveOrZero
        Integer displayOrder
) {
}
