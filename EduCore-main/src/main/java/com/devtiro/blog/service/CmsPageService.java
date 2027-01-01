package com.devtiro.blog.service;

import com.devtiro.blog.dto.cms.CmsPageRequest;
import com.devtiro.blog.dto.cms.CmsPageResponse;

import java.util.List;

public interface CmsPageService {
    CmsPageResponse save(CmsPageRequest request);
    CmsPageResponse get(String pageKey, String locale);
    CmsPageResponse getPublishedPage(String pageKey, String locale);
    List<CmsPageResponse> getPublished(String locale);
}
