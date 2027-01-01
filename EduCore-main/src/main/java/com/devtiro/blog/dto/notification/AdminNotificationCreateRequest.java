package com.devtiro.blog.dto.notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AdminNotificationCreateRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 5000) String message,
        @Size(max = 2048) String link,
        @Positive Long recipientId
) {
}
