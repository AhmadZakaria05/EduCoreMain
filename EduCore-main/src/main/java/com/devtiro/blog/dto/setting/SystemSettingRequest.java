package com.devtiro.blog.dto.setting;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SystemSettingRequest(
        @NotBlank @Size(max = 150)
        String settingKey,

        @Size(max = 50000)
        String settingValue,

        @NotNull
        Boolean editableByAdmin
) {
}
