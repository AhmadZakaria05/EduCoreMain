package com.devtiro.blog.service;

import com.devtiro.blog.dto.category.CategoryRequest;
import com.devtiro.blog.dto.category.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse create(CategoryRequest request);
    CategoryResponse update(Long id, CategoryRequest request);
    CategoryResponse getById(Long id);
    List<CategoryResponse> getAllActive();
    void deactivate(Long id);
}
