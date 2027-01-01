package com.devtiro.blog.dto.product;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record UpdateProductImageRequest(
        @Size(max = 2048)
        String imageUrl,

        @Size(max = 300)
        String altTextEn,

        @Size(max = 300)
        String altTextAr,

        Boolean conceptualRender,

        Boolean primaryImage,

        @PositiveOrZero
        Integer displayOrder
) {
}
