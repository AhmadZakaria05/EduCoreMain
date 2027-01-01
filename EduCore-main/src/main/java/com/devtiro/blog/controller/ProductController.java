package com.devtiro.blog.controller;

import com.devtiro.blog.dto.product.*;
import com.devtiro.blog.enums.AvailabilityStatus;
import com.devtiro.blog.enums.PricingMode;
import com.devtiro.blog.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ProductController {
    private final ProductService products;

    public ProductController(ProductService products) {
        this.products = products;
    }

    @GetMapping("/api/products")
    public Page<ProductSummaryResponse> searchPublic(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) AvailabilityStatus availability,
            @RequestParam(required = false) PricingMode pricingMode,
            @RequestParam(required = false) String keyword,
            Pageable pageable) {
        return products.searchPublic(categoryId, availability, pricingMode, keyword, pageable);
    }

    @GetMapping("/api/products/slug/{slug}")
    public ProductResponse getPublicBySlug(@PathVariable String slug) {
        return products.getBySlug(slug);
    }

    @GetMapping("/api/admin/products")
    public Page<ProductSummaryResponse> searchAdmin(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) AvailabilityStatus availability,
            @RequestParam(required = false) PricingMode pricingMode,
            Pageable pageable) {
        return products.searchAdmin(categoryId, availability, pricingMode, pageable);
    }

    @GetMapping("/api/admin/products/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return products.getById(id);
    }

    @PostMapping("/api/admin/products")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(products.create(request));
    }

    @PutMapping("/api/admin/products/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
        return products.update(id, request);
    }

    @DeleteMapping("/api/admin/products/{id}")
    public ResponseEntity<Void> hide(@PathVariable Long id) {
        products.hide(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/admin/products/{productId}/images")
    public ResponseEntity<ProductImageResponse> addImage(@PathVariable Long productId,
                                                          @Valid @RequestBody CreateProductImageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(products.addImage(productId, request));
    }

    @PutMapping("/api/admin/products/images/{imageId}")
    public ProductImageResponse updateImage(@PathVariable Long imageId,
                                             @Valid @RequestBody UpdateProductImageRequest request) {
        return products.updateImage(imageId, request);
    }

    @DeleteMapping("/api/admin/products/images/{imageId}")
    public ResponseEntity<Void> deleteImage(@PathVariable Long imageId) {
        products.deleteImage(imageId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/admin/products/{productId}/options")
    public ResponseEntity<ProductOptionResponse> addOption(@PathVariable Long productId,
                                                            @Valid @RequestBody CreateProductOptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(products.addOption(productId, request));
    }

    @PutMapping("/api/admin/products/options/{optionId}")
    public ProductOptionResponse updateOption(@PathVariable Long optionId,
                                               @Valid @RequestBody UpdateProductOptionRequest request) {
        return products.updateOption(optionId, request);
    }

    @DeleteMapping("/api/admin/products/options/{optionId}")
    public ResponseEntity<Void> deleteOption(@PathVariable Long optionId) {
        products.deleteOption(optionId);
        return ResponseEntity.noContent().build();
    }
}
