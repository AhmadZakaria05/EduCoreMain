package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.cms.FaqRequest;
import com.devtiro.blog.dto.cms.FaqResponse;
import com.devtiro.blog.entity.Faq;
import com.devtiro.blog.repository.FaqRepository;
import com.devtiro.blog.service.FaqService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FaqServiceImpl implements FaqService {
    private final FaqRepository faqs;
    private final ServiceMapper mapper;

    public FaqServiceImpl(FaqRepository faqs, ServiceMapper mapper) {
        this.faqs = faqs;
        this.mapper = mapper;
    }

    @Override
    public FaqResponse create(FaqRequest request) {
        Faq faq = new Faq();
        apply(faq, request);
        return mapper.faq(faqs.save(faq));
    }

    @Override
    public FaqResponse update(Long id, FaqRequest request) {
        Faq faq = faqs.findById(id).orElseThrow(() -> new EntityNotFoundException("FAQ not found: " + id));
        apply(faq, request);
        return mapper.faq(faqs.save(faq));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FaqResponse> getPublished() {
        return faqs.findByPublishedTrueOrderByDisplayOrderAsc().stream().map(mapper::faq).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FaqResponse> getAll() {
        return faqs.findAll().stream().map(mapper::faq).toList();
    }

    @Override
    public void delete(Long id) {
        if (!faqs.existsById(id)) throw new EntityNotFoundException("FAQ not found: " + id);
        faqs.deleteById(id);
    }

    private void apply(Faq f, FaqRequest r) {
        f.setQuestionEn(r.questionEn()); f.setQuestionAr(r.questionAr());
        f.setAnswerEn(r.answerEn()); f.setAnswerAr(r.answerAr());
        f.setDisplayOrder(r.displayOrder() == null ? 0 : r.displayOrder()); f.setPublished(r.published());
    }
}
