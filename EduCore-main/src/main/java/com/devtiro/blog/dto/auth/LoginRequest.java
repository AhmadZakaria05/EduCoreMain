package com.devtiro.blog.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Email @Size(max = 255)
        String email,

        @NotBlank @Size(min = 12, max = 255)
        String password
) {
}
