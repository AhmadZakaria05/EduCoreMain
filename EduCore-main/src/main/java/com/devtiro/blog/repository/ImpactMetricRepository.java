package com.devtiro.blog.repository;

import com.devtiro.blog.entity.ImpactMetric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImpactMetricRepository extends JpaRepository<ImpactMetric, Long> {

    List<ImpactMetric> findByApprovedTrue();

    List<ImpactMetric> findByCaseStudyIdAndApprovedTrue(Long caseStudyId);
}
