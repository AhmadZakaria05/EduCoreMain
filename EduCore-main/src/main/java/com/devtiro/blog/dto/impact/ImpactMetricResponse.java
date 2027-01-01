package com.devtiro.blog.dto.impact;

import java.time.LocalDateTime;

public record ImpactMetricResponse(
        Long id,
        Long caseStudyId,
        String metricKey,
        String labelEn,
        String labelAr,
        String metricValue,
        String verificationMethodEn,
        String verificationMethodAr,
        boolean approved,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
