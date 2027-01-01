package com.devtiro.blog.dto.request;

import com.devtiro.blog.enums.RequestStatus;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateCustomerRequest(
        RequestStatus status,

        @Positive
        Integer quantity,

        LocalDate targetDeadline,

        @Size(max = 5000)
        String description,

        @Size(max = 10000)
        String selectedOptionsJson,

        @Size(max = 10000)
        String technicalBrief,

        @Positive
        Long assignedAdminId,

        @Size(max = 2000)
        String internalNote,

        @Size(max = 2000)
        String clientFacingNote
) {
}
