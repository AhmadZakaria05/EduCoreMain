package com.devtiro.blog.dto.setting;

import java.time.LocalDateTime;

public record SystemSettingResponse(
        String settingKey,
        String settingValue,
        boolean editableByAdmin,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
