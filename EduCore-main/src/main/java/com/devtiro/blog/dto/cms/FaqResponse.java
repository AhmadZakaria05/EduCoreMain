package com.devtiro.blog.dto.cms;

import java.time.LocalDateTime;

public record FaqResponse(
        Long id,
        String questionEn,
        String questionAr,
        String answerEn,
        String answerAr,
        int displayOrder,
        boolean published,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
