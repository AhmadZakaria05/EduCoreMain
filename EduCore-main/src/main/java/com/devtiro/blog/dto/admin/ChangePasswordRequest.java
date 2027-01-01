package com.devtiro.blog.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank @Size(max = 255)
        String currentPassword,

        @NotBlank @Size(min = 12, max = 255)
        String newPassword
) {
}
