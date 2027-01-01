package com.devtiro.blog.dto.product;

public record ProductImageResponse(
        Long id,
        String imageUrl,
        String altTextEn,
        String altTextAr,
        boolean conceptualRender,
        boolean primaryImage,
        int displayOrder
) {
}
