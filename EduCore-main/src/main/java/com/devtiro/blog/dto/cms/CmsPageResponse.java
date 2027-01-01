package com.devtiro.blog.dto.cms;

import java.time.LocalDateTime;

public record CmsPageResponse(
        Long id,
        String pageKey,
        String locale,
        String title,
        String content,
        boolean published,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
