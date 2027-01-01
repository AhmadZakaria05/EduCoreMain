package com.devtiro.blog.dto.notification;

import jakarta.validation.constraints.NotNull;

public record AdminNotificationUpdateRequest(
        @NotNull
        Boolean read
) {
}
