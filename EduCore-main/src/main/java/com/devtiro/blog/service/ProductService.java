package com.devtiro.blog.service;

import com.devtiro.blog.dto.product.*;
import com.devtiro.blog.enums.AvailabilityStatus;
import com.devtiro.blog.enums.PricingMode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    ProductResponse create(CreateProductRequest request);
    ProductResponse update(Long id, UpdateProductRequest request);
    ProductResponse getById(Long id);
    ProductResponse getBySlug(String slug);
    Page<ProductSummaryResponse> searchPublic(Long categoryId, AvailabilityStatus status, PricingMode pricingMode, String keyword, Pageable pageable);
    Page<ProductSummaryResponse> searchAdmin(Long categoryId, AvailabilityStatus status, PricingMode pricingMode, Pageable pageable);
    ProductImageResponse addImage(Long productId, CreateProductImageRequest request);
    ProductImageResponse updateImage(Long imageId, UpdateProductImageRequest request);
    void deleteImage(Long imageId);
    ProductOptionResponse addOption(Long productId, CreateProductOptionRequest request);
    ProductOptionResponse updateOption(Long optionId, UpdateProductOptionRequest request);
    void deleteOption(Long optionId);
    void hide(Long id);
}
