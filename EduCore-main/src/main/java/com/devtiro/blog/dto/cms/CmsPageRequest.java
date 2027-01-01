package com.devtiro.blog.dto.cms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CmsPageRequest(
        @NotBlank @Size(max = 150)
        String pageKey,

        @NotBlank @Pattern(regexp = "^(ar|en)$")
        String locale,

        @NotBlank @Size(max = 300)
        String title,

        @Size(max = 50000)
        String content,

        @NotNull
        Boolean published
) {
}
