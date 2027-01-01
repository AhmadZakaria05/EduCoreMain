package com.devtiro.blog.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateProductImageRequest(
        @NotBlank @Size(max = 2048)
        String imageUrl,

        @Size(max = 300)
        String altTextEn,

        @Size(max = 300)
        String altTextAr,

        @NotNull
        Boolean conceptualRender,

        @NotNull
        Boolean primaryImage,

        @PositiveOrZero
        Integer displayOrder
) {
}
