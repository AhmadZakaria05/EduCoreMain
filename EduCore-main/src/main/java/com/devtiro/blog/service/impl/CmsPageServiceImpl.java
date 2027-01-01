package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.cms.CmsPageRequest;
import com.devtiro.blog.dto.cms.CmsPageResponse;
import com.devtiro.blog.entity.CmsPage;
import com.devtiro.blog.repository.CmsPageRepository;
import com.devtiro.blog.service.CmsPageService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CmsPageServiceImpl implements CmsPageService {
    private final CmsPageRepository pages;
    private final ServiceMapper mapper;

    public CmsPageServiceImpl(CmsPageRepository pages, ServiceMapper mapper) {
        this.pages = pages;
        this.mapper = mapper;
    }

    @Override
    public CmsPageResponse save(CmsPageRequest request) {
        CmsPage page = pages.findByPageKeyAndLocale(request.pageKey(), request.locale()).orElseGet(CmsPage::new);
        page.setPageKey(request.pageKey()); page.setLocale(request.locale()); page.setTitle(request.title());
        page.setContent(request.content()); page.setPublished(request.published());
        return mapper.cmsPage(pages.save(page));
    }

    @Override
    @Transactional(readOnly = true)
    public CmsPageResponse get(String pageKey, String locale) {
        return pages.findByPageKeyAndLocale(pageKey, locale).map(mapper::cmsPage)
                .orElseThrow(() -> new EntityNotFoundException("CMS page not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public CmsPageResponse getPublishedPage(String pageKey, String locale) {
        return pages.findByPageKeyAndLocale(pageKey, locale).filter(CmsPage::isPublished).map(mapper::cmsPage)
                .orElseThrow(() -> new EntityNotFoundException("CMS page not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CmsPageResponse> getPublished(String locale) {
        return pages.findByLocaleAndPublishedTrue(locale).stream().map(mapper::cmsPage).toList();
    }
}
