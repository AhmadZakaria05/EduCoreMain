package com.devtiro.blog.dto.product;

import com.devtiro.blog.enums.OptionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateProductOptionRequest(
        @NotBlank @Size(max = 150)
        String nameEn,

        @NotBlank @Size(max = 150)
        String nameAr,

        @NotNull
        OptionType type,

        @Size(max = 5000)
        String allowedValuesJson,

        @DecimalMin(value = "0.00")
        BigDecimal priceDelta,

        @DecimalMin(value = "0.0001")
        BigDecimal priceMultiplier,

        @NotNull
        Boolean required,

        @PositiveOrZero
        Integer displayOrder
) {
}
