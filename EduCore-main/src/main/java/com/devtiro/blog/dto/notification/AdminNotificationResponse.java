package com.devtiro.blog.dto.notification;

import java.time.LocalDateTime;

public record AdminNotificationResponse(
        Long id,
        String title,
        String message,
        String link,
        boolean read,
        Long recipientId,
        LocalDateTime createdAt
) {
}
