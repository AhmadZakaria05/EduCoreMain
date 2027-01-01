package com.devtiro.blog.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrackCustomerRequestRequest(
        @NotBlank @Size(max = 100)
        String referenceNumber,

        @Email @Size(max = 255)
        String email,

        @Size(max = 50)
        String phone
) {
}
