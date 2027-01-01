package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.product.*;
import com.devtiro.blog.entity.*;
import com.devtiro.blog.enums.AvailabilityStatus;
import com.devtiro.blog.enums.PricingMode;
import com.devtiro.blog.repository.*;
import com.devtiro.blog.service.ProductService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ProductImageRepository images;
    private final ProductOptionRepository options;
    private final ServiceMapper mapper;

    public ProductServiceImpl(ProductRepository products, CategoryRepository categories,
                              ProductImageRepository images, ProductOptionRepository options,
                              ServiceMapper mapper) {
        this.products = products;
        this.categories = categories;
        this.images = images;
        this.options = options;
        this.mapper = mapper;
    }

    @Override
    public ProductResponse create(CreateProductRequest request) {
        ensureSlugAvailable(request.slug(), null);
        validatePricing(request.pricingMode(), request.fixedPrice(), request.estimatedMinPrice(), request.estimatedMaxPrice());
        Product product = new Product();
        product.setCategory(categories.findById(request.categoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found: " + request.categoryId())));
        apply(product, request);
        product = products.save(product);
        if (request.images() != null) {
            for (CreateProductImageRequest image : request.images()) {
                images.save(newImage(product, image));
            }
        }
        if (request.options() != null) {
            for (CreateProductOptionRequest option : request.options()) {
                options.save(newOption(product, option));
            }
        }
        return response(product);
    }

    @Override
    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product product = product(id);
        if (request.slug() != null) ensureSlugAvailable(request.slug(), id);
        validatePricing(
                request.pricingMode() == null ? product.getPricingMode() : request.pricingMode(),
                request.fixedPrice() == null ? product.getFixedPrice() : request.fixedPrice(),
                request.estimatedMinPrice() == null ? product.getEstimatedMinPrice() : request.estimatedMinPrice(),
                request.estimatedMaxPrice() == null ? product.getEstimatedMaxPrice() : request.estimatedMaxPrice());
        if (request.categoryId() != null) {
            product.setCategory(categories.findById(request.categoryId())
                    .orElseThrow(() -> new EntityNotFoundException("Category not found: " + request.categoryId())));
        }
        if (request.titleEn() != null) product.setTitleEn(request.titleEn());
        if (request.titleAr() != null) product.setTitleAr(request.titleAr());
        if (request.slug() != null) product.setSlug(request.slug());
        if (request.descriptionEn() != null) product.setDescriptionEn(request.descriptionEn());
        if (request.descriptionAr() != null) product.setDescriptionAr(request.descriptionAr());
        if (request.specificationsEn() != null) product.setSpecificationsEn(request.specificationsEn());
        if (request.specificationsAr() != null) product.setSpecificationsAr(request.specificationsAr());
        if (request.availabilityStatus() != null) product.setAvailabilityStatus(request.availabilityStatus());
        if (request.pricingMode() != null) product.setPricingMode(request.pricingMode());
        if (request.fixedPrice() != null) product.setFixedPrice(request.fixedPrice());
        if (request.estimatedMinPrice() != null) product.setEstimatedMinPrice(request.estimatedMinPrice());
        if (request.estimatedMaxPrice() != null) product.setEstimatedMaxPrice(request.estimatedMaxPrice());
        if (request.currency() != null) product.setCurrency(request.currency());
        if (request.estimatedLeadTimeDays() != null) product.setEstimatedLeadTimeDays(request.estimatedLeadTimeDays());
        if (request.published() != null) product.setPublished(request.published());
        if (request.deleted() != null) product.setDeleted(request.deleted());
        return response(products.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        Product p = products.findById(id).orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
        if (p.isDeleted()) throw new EntityNotFoundException("Product not found: " + id);
        return response(p);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getBySlug(String slug) {
        Product p = products.findBySlug(slug).filter(x -> !x.isDeleted() && x.isPublished())
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));
        return response(p);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductSummaryResponse> searchPublic(Long categoryId, AvailabilityStatus status,
                                                     PricingMode pricingMode, String keyword, Pageable pageable) {
        String query = keyword == null || keyword.isBlank() ? null : keyword.trim();
        return products.searchPublicProducts(categoryId, status, pricingMode, query, pageable)
                .map(p -> mapper.productSummary(p, images.findByProductIdAndPrimaryImageTrue(p.getId()).orElse(null)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductSummaryResponse> searchAdmin(Long categoryId, AvailabilityStatus status,
                                                    PricingMode pricingMode, Pageable pageable) {
        return products.findAdminProducts(categoryId, status, pricingMode, pageable)
                .map(p -> mapper.productSummary(p, images.findByProductIdAndPrimaryImageTrue(p.getId()).orElse(null)));
    }

    @Override
    public ProductImageResponse addImage(Long productId, CreateProductImageRequest request) {
        Product p = product(productId);
        if (Boolean.TRUE.equals(request.primaryImage())) clearPrimaryImage(p.getId(), null);
        ProductImage image = images.save(newImage(p, request));
        return mapper.productImage(image);
    }

    @Override
    public ProductImageResponse updateImage(Long imageId, UpdateProductImageRequest request) {
        ProductImage image = images.findById(imageId)
                .orElseThrow(() -> new EntityNotFoundException("Product image not found: " + imageId));
        if (Boolean.TRUE.equals(request.primaryImage())) clearPrimaryImage(image.getProduct().getId(), imageId);
        if (request.imageUrl() != null) image.setImageUrl(request.imageUrl());
        if (request.altTextEn() != null) image.setAltTextEn(request.altTextEn());
        if (request.altTextAr() != null) image.setAltTextAr(request.altTextAr());
        if (request.conceptualRender() != null) image.setConceptualRender(request.conceptualRender());
        if (request.primaryImage() != null) image.setPrimaryImage(request.primaryImage());
        if (request.displayOrder() != null) image.setDisplayOrder(request.displayOrder());
        return mapper.productImage(images.save(image));
    }

    @Override
    public void deleteImage(Long imageId) {
        if (!images.existsById(imageId)) throw new EntityNotFoundException("Product image not found: " + imageId);
        images.deleteById(imageId);
    }

    @Override
    public ProductOptionResponse addOption(Long productId, CreateProductOptionRequest request) {
        ProductOption option = options.save(newOption(product(productId), request));
        return mapper.productOption(option);
    }

    @Override
    public ProductOptionResponse updateOption(Long optionId, UpdateProductOptionRequest request) {
        ProductOption option = options.findById(optionId)
                .orElseThrow(() -> new EntityNotFoundException("Product option not found: " + optionId));
        if (request.nameEn() != null) option.setNameEn(request.nameEn());
        if (request.nameAr() != null) option.setNameAr(request.nameAr());
        if (request.type() != null) option.setType(request.type());
        if (request.allowedValuesJson() != null) option.setAllowedValuesJson(request.allowedValuesJson());
        if (request.priceDelta() != null) option.setPriceDelta(request.priceDelta());
        if (request.priceMultiplier() != null) option.setPriceMultiplier(request.priceMultiplier());
        if (request.required() != null) option.setRequired(request.required());
        if (request.displayOrder() != null) option.setDisplayOrder(request.displayOrder());
        return mapper.productOption(options.save(option));
    }

    @Override
    public void deleteOption(Long optionId) {
        if (!options.existsById(optionId)) throw new EntityNotFoundException("Product option not found: " + optionId);
        options.deleteById(optionId);
    }

    @Override
    public void hide(Long id) {
        Product p = product(id);
        p.setPublished(false);
    }

    private Product product(Long id) {
        return products.findById(id).filter(p -> !p.isDeleted())
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
    }

    private ProductResponse response(Product p) {
        return mapper.product(p, images.findByProductIdOrderByDisplayOrderAsc(p.getId()),
                options.findByProductIdOrderByDisplayOrderAsc(p.getId()));
    }

    private void clearPrimaryImage(Long productId, Long exceptId) {
        for (ProductImage existing : images.findByProductIdOrderByDisplayOrderAsc(productId)) {
            if (existing.isPrimaryImage() && !existing.getId().equals(exceptId)) existing.setPrimaryImage(false);
        }
    }

    private void validatePricing(PricingMode mode, java.math.BigDecimal fixed,
                                 java.math.BigDecimal minimum, java.math.BigDecimal maximum) {
        if (mode == PricingMode.FIXED && fixed == null)
            throw new IllegalArgumentException("Fixed pricing requires a fixed price");
        if (mode == PricingMode.ESTIMATED && (minimum == null || maximum == null))
            throw new IllegalArgumentException("Estimated pricing requires minimum and maximum prices");
        if (minimum != null && maximum != null && minimum.compareTo(maximum) > 0)
            throw new IllegalArgumentException("Estimated minimum price cannot exceed maximum price");
    }

    private void ensureSlugAvailable(String slug, Long currentId) {
        products.findBySlug(slug).filter(p -> !p.getId().equals(currentId))
                .ifPresent(p -> { throw new IllegalArgumentException("Product slug already exists"); });
    }

    private void apply(Product p, CreateProductRequest r) {
        p.setTitleEn(r.titleEn()); p.setTitleAr(r.titleAr()); p.setSlug(r.slug());
        p.setDescriptionEn(r.descriptionEn()); p.setDescriptionAr(r.descriptionAr());
        p.setSpecificationsEn(r.specificationsEn()); p.setSpecificationsAr(r.specificationsAr());
        p.setAvailabilityStatus(r.availabilityStatus()); p.setPricingMode(r.pricingMode());
        p.setFixedPrice(r.fixedPrice()); p.setEstimatedMinPrice(r.estimatedMinPrice());
        p.setEstimatedMaxPrice(r.estimatedMaxPrice()); p.setCurrency(r.currency());
        p.setEstimatedLeadTimeDays(r.estimatedLeadTimeDays()); p.setPublished(r.published());
    }

    private ProductImage newImage(Product p, CreateProductImageRequest r) {
        ProductImage i = new ProductImage();
        i.setProduct(p); i.setImageUrl(r.imageUrl()); i.setAltTextEn(r.altTextEn()); i.setAltTextAr(r.altTextAr());
        i.setConceptualRender(r.conceptualRender()); i.setPrimaryImage(r.primaryImage());
        i.setDisplayOrder(r.displayOrder() == null ? 0 : r.displayOrder());
        return i;
    }

    private ProductOption newOption(Product p, CreateProductOptionRequest r) {
        ProductOption o = new ProductOption();
        o.setProduct(p); o.setNameEn(r.nameEn()); o.setNameAr(r.nameAr()); o.setType(r.type());
        o.setAllowedValuesJson(r.allowedValuesJson()); o.setPriceDelta(r.priceDelta());
        o.setPriceMultiplier(r.priceMultiplier()); o.setRequired(r.required());
        o.setDisplayOrder(r.displayOrder() == null ? 0 : r.displayOrder());
        return o;
    }
}
