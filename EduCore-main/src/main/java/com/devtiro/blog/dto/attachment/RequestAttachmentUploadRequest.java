package com.devtiro.blog.dto.attachment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.web.multipart.MultipartFile;

public record RequestAttachmentUploadRequest(
        @NotNull @Positive Long requestId,
        @NotNull MultipartFile file
) {
}
