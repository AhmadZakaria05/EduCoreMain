package com.devtiro.blog.dto.cms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record FaqRequest(
        @NotBlank @Size(max = 300)
        String questionEn,

        @NotBlank @Size(max = 300)
        String questionAr,

        @NotBlank @Size(max = 5000)
        String answerEn,

        @NotBlank @Size(max = 5000)
        String answerAr,

        @PositiveOrZero
        Integer displayOrder,

        @NotNull
        Boolean published
) {
}
