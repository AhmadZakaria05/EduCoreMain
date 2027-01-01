package com.devtiro.blog.dto.caseStudy;

import com.devtiro.blog.enums.CaseStudyStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CaseStudyRequest(
        @NotBlank @Size(max = 300) String titleEn,
        @NotBlank @Size(max = 300) String titleAr,
        @Size(max = 150) String categoryTrack,
        @Size(max = 10000) String backgroundEn,
        @Size(max = 10000) String backgroundAr,
        @Size(max = 10000) String identifiedNeedEn,
        @Size(max = 10000) String identifiedNeedAr,
        @Size(max = 10000) String solutionEn,
        @Size(max = 10000) String solutionAr,
        @Size(max = 10000) String educoreRoleEn,
        @Size(max = 10000) String educoreRoleAr,
        @NotNull CaseStudyStatus status,
        @Size(max = 10000) String verifiedEvidenceEn,
        @Size(max = 10000) String verifiedEvidenceAr,
        @Size(max = 10000) String limitationsNextStepsEn,
        @Size(max = 10000) String limitationsNextStepsAr,
        @NotNull Boolean published
) {
}
