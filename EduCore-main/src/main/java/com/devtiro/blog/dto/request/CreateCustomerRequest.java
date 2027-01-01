package com.devtiro.blog.dto.request;

import com.devtiro.blog.enums.RequestType;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateCustomerRequest(
        @NotNull
        RequestType requestType,

        @NotBlank @Size(max = 200)
        String contactName,

        @Email @Size(max = 255)
        String contactEmail,

        @Size(max = 50)
        String contactPhone,

        @Size(max = 200)
        String organization,

        @Size(max = 100)
        String city,

        @Size(max = 100)
        String country,

        @Size(max = 100)
        String organizationType,

        @Positive
        Integer quantity,

        @FutureOrPresent
        LocalDate targetDeadline,

        @Size(max = 5000)
        String description,

        @Size(max = 10000)
        String selectedOptionsJson,

        @Size(max = 10000)
        String technicalBrief,

        @Positive
        Long productId,

        @NotNull
        Boolean privacyConsent,

        @Size(max = 100)
        String sourcePage
) {
}
