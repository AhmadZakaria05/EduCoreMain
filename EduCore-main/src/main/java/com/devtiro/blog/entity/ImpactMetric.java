package com.devtiro.blog.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "impact_metrics")
public class ImpactMetric extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_study_id")
    private CaseStudy caseStudy;

    @Column(nullable = false)
    private String metricKey;

    @Column(nullable = false)
    private String labelEn;

    @Column(nullable = false)
    private String labelAr;

    @Column(nullable = false)
    private String metricValue;

    @Column(columnDefinition = "TEXT")
    private String verificationMethodEn;

    @Column(columnDefinition = "TEXT")
    private String verificationMethodAr;

    @Column(nullable = false)
    private boolean approved = false;
}
