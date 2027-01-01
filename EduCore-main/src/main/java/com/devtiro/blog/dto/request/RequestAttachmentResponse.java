package com.devtiro.blog.dto.request;

import java.time.LocalDateTime;

public record RequestAttachmentResponse(
        Long id,
        String originalFileName,
        String mimeType,
        long fileSize,
        LocalDateTime createdAt
) {
}
