package com.devtiro.blog.dto.category;

import com.devtiro.blog.enums.CategoryCode;

import java.time.LocalDateTime;

public record CategoryResponse(
        Long id,
        CategoryCode code,
        String nameEn,
        String nameAr,
        String descriptionEn,
        String descriptionAr,
        String slug,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
