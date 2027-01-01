package com.devtiro.blog.dto.category;

import com.devtiro.blog.enums.CategoryCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotNull
        CategoryCode code,

        @NotBlank @Size(max = 150)
        String nameEn,

        @NotBlank @Size(max = 150)
        String nameAr,

        @Size(max = 5000)
        String descriptionEn,

        @Size(max = 5000)
        String descriptionAr,

        @NotBlank @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$")
        @Size(max = 220)
        String slug,

        @NotNull
        Boolean active
) {
}
