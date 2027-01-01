package com.devtiro.blog.dto.quotation;

import java.math.BigDecimal;

public record QuotationItemResponse(
        Long id,
        String descriptionEn,
        String descriptionAr,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
