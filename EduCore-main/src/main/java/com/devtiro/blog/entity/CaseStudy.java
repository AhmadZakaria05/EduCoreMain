package com.devtiro.blog.entity;

import com.devtiro.blog.enums.CaseStudyStatus;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "case_studies")
public class CaseStudy extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titleEn;

    @Column(nullable = false)
    private String titleAr;

    @Column
    private String categoryTrack;

    @Column(columnDefinition = "TEXT")
    private String backgroundEn;

    @Column(columnDefinition = "TEXT")
    private String backgroundAr;

    @Column(columnDefinition = "TEXT")
    private String identifiedNeedEn;

    @Column(columnDefinition = "TEXT")
    private String identifiedNeedAr;

    @Column(columnDefinition = "TEXT")
    private String solutionEn;

    @Column(columnDefinition = "TEXT")
    private String solutionAr;

    @Column(columnDefinition = "TEXT")
    private String educoreRoleEn;

    @Column(columnDefinition = "TEXT")
    private String educoreRoleAr;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CaseStudyStatus status;

    @Column(columnDefinition = "TEXT")
    private String verifiedEvidenceEn;

    @Column(columnDefinition = "TEXT")
    private String verifiedEvidenceAr;

    @Column(columnDefinition = "TEXT")
    private String limitationsNextStepsEn;

    @Column(columnDefinition = "TEXT")
    private String limitationsNextStepsAr;

    @Column(nullable = false)
    private boolean published = false;
}
