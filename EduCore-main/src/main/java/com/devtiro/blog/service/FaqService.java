package com.devtiro.blog.service;

import com.devtiro.blog.dto.cms.FaqRequest;
import com.devtiro.blog.dto.cms.FaqResponse;

import java.util.List;

public interface FaqService {
    FaqResponse create(FaqRequest request);
    FaqResponse update(Long id, FaqRequest request);
    List<FaqResponse> getPublished();
    List<FaqResponse> getAll();
    void delete(Long id);
}
