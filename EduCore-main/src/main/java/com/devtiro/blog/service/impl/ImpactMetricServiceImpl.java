package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.impact.ImpactMetricRequest;
import com.devtiro.blog.dto.impact.ImpactMetricResponse;
import com.devtiro.blog.entity.CaseStudy;
import com.devtiro.blog.entity.ImpactMetric;
import com.devtiro.blog.repository.CaseStudyRepository;
import com.devtiro.blog.repository.ImpactMetricRepository;
import com.devtiro.blog.service.ImpactMetricService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ImpactMetricServiceImpl implements ImpactMetricService {
    private final ImpactMetricRepository metrics;
    private final CaseStudyRepository studies;
    private final ServiceMapper mapper;

    public ImpactMetricServiceImpl(ImpactMetricRepository metrics, CaseStudyRepository studies, ServiceMapper mapper) {
        this.metrics = metrics;
        this.studies = studies;
        this.mapper = mapper;
    }

    @Override
    public ImpactMetricResponse create(ImpactMetricRequest request) {
        ImpactMetric metric = new ImpactMetric();
        apply(metric, request);
        return mapper.impactMetric(metrics.save(metric));
    }

    @Override
    public ImpactMetricResponse update(Long id, ImpactMetricRequest request) {
        ImpactMetric metric = metrics.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Impact metric not found: " + id));
        apply(metric, request);
        return mapper.impactMetric(metrics.save(metric));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImpactMetricResponse> getApproved() {
        return metrics.findByApprovedTrue().stream().map(mapper::impactMetric).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImpactMetricResponse> getByCaseStudy(Long caseStudyId, boolean includeUnapproved) {
        if (!studies.existsById(caseStudyId)) throw new EntityNotFoundException("Case study not found: " + caseStudyId);
        List<ImpactMetric> result = includeUnapproved
                ? metrics.findAll().stream().filter(m -> m.getCaseStudy() != null
                        && m.getCaseStudy().getId().equals(caseStudyId)).toList()
                : metrics.findByCaseStudyIdAndApprovedTrue(caseStudyId);
        return result.stream().map(mapper::impactMetric).toList();
    }

    private void apply(ImpactMetric m, ImpactMetricRequest r) {
        if (r.caseStudyId() == null) m.setCaseStudy(null);
        else {
            CaseStudy study = studies.findById(r.caseStudyId())
                    .orElseThrow(() -> new EntityNotFoundException("Case study not found: " + r.caseStudyId()));
            m.setCaseStudy(study);
        }
        m.setMetricKey(r.metricKey()); m.setLabelEn(r.labelEn()); m.setLabelAr(r.labelAr());
        m.setMetricValue(r.metricValue()); m.setVerificationMethodEn(r.verificationMethodEn());
        m.setVerificationMethodAr(r.verificationMethodAr()); m.setApproved(r.approved());
    }
}
