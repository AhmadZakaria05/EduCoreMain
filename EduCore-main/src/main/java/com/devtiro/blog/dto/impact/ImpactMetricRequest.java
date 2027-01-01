package com.devtiro.blog.dto.impact;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ImpactMetricRequest(
        @Positive
        Long caseStudyId,

        @NotBlank @Size(max = 150)
        String metricKey,

        @NotBlank @Size(max = 200)
        String labelEn,

        @NotBlank @Size(max = 200)
        String labelAr,

        @NotBlank @Size(max = 500)
        String metricValue,

        @Size(max = 5000)
        String verificationMethodEn,

        @Size(max = 5000)
        String verificationMethodAr,

        @NotNull
        Boolean approved
) {
}
