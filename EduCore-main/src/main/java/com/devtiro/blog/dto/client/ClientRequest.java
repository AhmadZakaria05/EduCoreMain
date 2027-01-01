package com.devtiro.blog.dto.client;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientRequest(
        @NotBlank @Size(max = 200)
        String name,

        @Email @Size(max = 255)
        String email,

        @Size(max = 50)
        String phone,

        @Size(max = 200)
        String organization,

        @Size(max = 100)
        String city,

        @Size(max = 100)
        String country,

        @Size(max = 100)
        String organizationType
) {
}
