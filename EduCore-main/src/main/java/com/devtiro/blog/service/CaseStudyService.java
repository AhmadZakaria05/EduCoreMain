package com.devtiro.blog.service;

import com.devtiro.blog.dto.caseStudy.CaseStudyRequest;
import com.devtiro.blog.dto.caseStudy.CaseStudyResponse;

import java.util.List;

public interface CaseStudyService {
    CaseStudyResponse create(CaseStudyRequest request);
    CaseStudyResponse update(Long id, CaseStudyRequest request);
    CaseStudyResponse getById(Long id, boolean publicView);
    List<CaseStudyResponse> getPublished();
    List<CaseStudyResponse> getAll();
    void hide(Long id);
}
