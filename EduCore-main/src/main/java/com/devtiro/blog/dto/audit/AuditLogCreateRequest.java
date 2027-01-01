package com.devtiro.blog.dto.audit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AuditLogCreateRequest(
        @Positive Long adminId,
        @NotBlank @Size(max = 100) String action,
        @NotBlank @Size(max = 100) String entityType,
        @Size(max = 100) String entityId,
        @Size(max = 10000) String details,
        @Size(max = 100) String ipAddress
) {
}
