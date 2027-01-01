package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.caseStudy.CaseStudyRequest;
import com.devtiro.blog.dto.caseStudy.CaseStudyResponse;
import com.devtiro.blog.entity.CaseStudy;
import com.devtiro.blog.repository.CaseStudyRepository;
import com.devtiro.blog.service.CaseStudyService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CaseStudyServiceImpl implements CaseStudyService {
    private final CaseStudyRepository studies;
    private final ServiceMapper mapper;

    public CaseStudyServiceImpl(CaseStudyRepository studies, ServiceMapper mapper) {
        this.studies = studies;
        this.mapper = mapper;
    }

    @Override
    public CaseStudyResponse create(CaseStudyRequest request) {
        CaseStudy study = new CaseStudy();
        apply(study, request);
        return mapper.caseStudy(studies.save(study));
    }

    @Override
    public CaseStudyResponse update(Long id, CaseStudyRequest request) {
        CaseStudy study = studies.findById(id).orElseThrow(() -> new EntityNotFoundException("Case study not found: " + id));
        apply(study, request);
        return mapper.caseStudy(studies.save(study));
    }

    @Override
    @Transactional(readOnly = true)
    public CaseStudyResponse getById(Long id, boolean publicView) {
        CaseStudy study = publicView
                ? studies.findByIdAndPublishedTrue(id).orElseThrow(() -> new EntityNotFoundException("Case study not found"))
                : studies.findById(id).orElseThrow(() -> new EntityNotFoundException("Case study not found: " + id));
        return mapper.caseStudy(study);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CaseStudyResponse> getPublished() {
        return studies.findByPublishedTrueOrderByCreatedAtDesc().stream().map(mapper::caseStudy).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CaseStudyResponse> getAll() {
        return studies.findAll().stream().map(mapper::caseStudy).toList();
    }

    @Override
    public void hide(Long id) {
        CaseStudy study = studies.findById(id).orElseThrow(() -> new EntityNotFoundException("Case study not found: " + id));
        study.setPublished(false);
    }

    private void apply(CaseStudy c, CaseStudyRequest r) {
        c.setTitleEn(r.titleEn()); c.setTitleAr(r.titleAr()); c.setCategoryTrack(r.categoryTrack());
        c.setBackgroundEn(r.backgroundEn()); c.setBackgroundAr(r.backgroundAr());
        c.setIdentifiedNeedEn(r.identifiedNeedEn()); c.setIdentifiedNeedAr(r.identifiedNeedAr());
        c.setSolutionEn(r.solutionEn()); c.setSolutionAr(r.solutionAr());
        c.setEducoreRoleEn(r.educoreRoleEn()); c.setEducoreRoleAr(r.educoreRoleAr());
        c.setStatus(r.status()); c.setVerifiedEvidenceEn(r.verifiedEvidenceEn());
        c.setVerifiedEvidenceAr(r.verifiedEvidenceAr()); c.setLimitationsNextStepsEn(r.limitationsNextStepsEn());
        c.setLimitationsNextStepsAr(r.limitationsNextStepsAr()); c.setPublished(r.published());
    }
}
