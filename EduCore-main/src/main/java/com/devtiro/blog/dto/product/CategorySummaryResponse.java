package com.devtiro.blog.dto.product;

import com.devtiro.blog.enums.CategoryCode;

public record CategorySummaryResponse(
        Long id,
        CategoryCode code,
        String nameEn,
        String nameAr,
        String slug
) {
}
