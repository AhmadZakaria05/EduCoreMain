package com.devtiro.blog.service;

import com.devtiro.blog.dto.impact.ImpactMetricRequest;
import com.devtiro.blog.dto.impact.ImpactMetricResponse;

import java.util.List;

public interface ImpactMetricService {
    ImpactMetricResponse create(ImpactMetricRequest request);
    ImpactMetricResponse update(Long id, ImpactMetricRequest request);
    List<ImpactMetricResponse> getApproved();
    List<ImpactMetricResponse> getByCaseStudy(Long caseStudyId, boolean includeUnapproved);
}
