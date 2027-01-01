package com.devtiro.blog.dto.admin;

import com.devtiro.blog.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdminUserRequest(
        @NotBlank @Size(max = 200)
        String name,

        @NotBlank @Email @Size(max = 255)
        String email,

        @Size(min = 12, max = 255)
        String password,

        @NotNull
        UserRole role,

        @NotNull
        Boolean active
) {
}
