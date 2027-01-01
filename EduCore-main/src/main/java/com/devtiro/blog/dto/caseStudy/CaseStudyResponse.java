package com.devtiro.blog.dto.caseStudy;

import com.devtiro.blog.enums.CaseStudyStatus;

import java.time.LocalDateTime;

public record CaseStudyResponse(
        Long id,
        String titleEn,
        String titleAr,
        String categoryTrack,
        String backgroundEn,
        String backgroundAr,
        String identifiedNeedEn,
        String identifiedNeedAr,
        String solutionEn,
        String solutionAr,
        String educoreRoleEn,
        String educoreRoleAr,
        CaseStudyStatus status,
        String verifiedEvidenceEn,
        String verifiedEvidenceAr,
        String limitationsNextStepsEn,
        String limitationsNextStepsAr,
        boolean published,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
