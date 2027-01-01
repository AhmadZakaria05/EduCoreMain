package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.category.CategoryRequest;
import com.devtiro.blog.dto.category.CategoryResponse;
import com.devtiro.blog.entity.Category;
import com.devtiro.blog.repository.CategoryRepository;
import com.devtiro.blog.service.CategoryService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categories;
    private final ServiceMapper mapper;

    public CategoryServiceImpl(CategoryRepository categories, ServiceMapper mapper) {
        this.categories = categories;
        this.mapper = mapper;
    }

    @Override
    public CategoryResponse create(CategoryRequest request) {
        if (categories.findByCode(request.code()).isPresent() || categories.findBySlug(request.slug()).isPresent())
            throw new IllegalArgumentException("Category code or slug already exists");
        Category c = new Category();
        apply(c, request);
        return mapper.category(categories.save(c));
    }

    @Override
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category c = categories.findById(id).orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
        categories.findByCode(request.code()).filter(x -> !x.getId().equals(id))
                .ifPresent(x -> { throw new IllegalArgumentException("Category code already exists"); });
        categories.findBySlug(request.slug()).filter(x -> !x.getId().equals(id))
                .ifPresent(x -> { throw new IllegalArgumentException("Category slug already exists"); });
        apply(c, request);
        return mapper.category(categories.save(c));
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return categories.findById(id).map(mapper::category)
                .orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllActive() {
        return categories.findAll().stream().filter(Category::isActive).map(mapper::category).toList();
    }

    @Override
    public void deactivate(Long id) {
        Category c = categories.findById(id).orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
        c.setActive(false);
    }

    private void apply(Category c, CategoryRequest r) {
        c.setCode(r.code()); c.setNameEn(r.nameEn()); c.setNameAr(r.nameAr());
        c.setDescriptionEn(r.descriptionEn()); c.setDescriptionAr(r.descriptionAr());
        c.setSlug(r.slug()); c.setActive(r.active());
    }
}
