package com.devtiro.blog.dto.audit;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        Long adminId,
        String adminName,
        String action,
        String entityType,
        String entityId,
        String details,
        String ipAddress,
        LocalDateTime createdAt
) {
}
