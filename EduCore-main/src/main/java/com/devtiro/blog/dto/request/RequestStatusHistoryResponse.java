package com.devtiro.blog.dto.request;

import com.devtiro.blog.enums.RequestStatus;

import java.time.LocalDateTime;

public record RequestStatusHistoryResponse(
        Long id,
        RequestStatus status,
        Long actingAdminId,
        String internalNote,
        String clientFacingNote,
        LocalDateTime createdAt
) {
}
