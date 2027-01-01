package com.devtiro.blog.dto.attachment;

import java.time.LocalDateTime;

public record RequestAttachmentUploadResponse(
        Long id,
        String originalFileName,
        String mimeType,
        long fileSize,
        LocalDateTime createdAt
) {
}
