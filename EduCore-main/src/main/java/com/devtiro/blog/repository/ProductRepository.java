package com.devtiro.blog.repository;

import com.devtiro.blog.entity.Product;
import com.devtiro.blog.enums.AvailabilityStatus;
import com.devtiro.blog.enums.PricingMode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySlug(String slug);

    @Query("""
            select p from Product p
            where p.deleted = false
              and p.published = true
              and (:categoryId is null or p.category.id = :categoryId)
              and (:availability is null or p.availabilityStatus = :availability)
              and (:pricingMode is null or p.pricingMode = :pricingMode)
              and (:keyword is null or lower(p.titleEn) like lower(concat('%', :keyword, '%'))
                   or lower(p.titleAr) like lower(concat('%', :keyword, '%'))
                   or lower(p.descriptionEn) like lower(concat('%', :keyword, '%'))
                   or lower(p.descriptionAr) like lower(concat('%', :keyword, '%')))
            """)
    Page<Product> searchPublicProducts(
            @Param("categoryId") Long categoryId,
            @Param("availability") AvailabilityStatus availability,
            @Param("pricingMode") PricingMode pricingMode,
            @Param("keyword") String keyword,
            Pageable pageable);

    @Query("""
            select p from Product p
            where p.deleted = false
              and (:categoryId is null or p.category.id = :categoryId)
              and (:availability is null or p.availabilityStatus = :availability)
              and (:pricingMode is null or p.pricingMode = :pricingMode)
            """)
    Page<Product> findAdminProducts(
            @Param("categoryId") Long categoryId,
            @Param("availability") AvailabilityStatus availability,
            @Param("pricingMode") PricingMode pricingMode,
            Pageable pageable);

    long countByPublishedTrueAndDeletedFalse();
}
