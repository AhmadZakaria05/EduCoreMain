package com.devtiro.blog.dto.request;

import com.devtiro.blog.enums.RequestStatus;

import java.time.LocalDateTime;

public record PublicStatusHistoryResponse(
        RequestStatus status,
        String clientFacingNote,
        LocalDateTime createdAt
) {
}
