package com.devtiro.blog.entity;

import com.devtiro.blog.enums.AvailabilityStatus;
import com.devtiro.blog.enums.PricingMode;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titleEn;

    @Column(nullable = false)
    private String titleAr;

    @Column(nullable = false)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String descriptionEn;

    @Column(columnDefinition = "TEXT")
    private String descriptionAr;

    @Column(columnDefinition = "TEXT")
    private String specificationsEn;

    @Column(columnDefinition = "TEXT")
    private String specificationsAr;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AvailabilityStatus availabilityStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PricingMode pricingMode;

    @Column(precision = 12, scale = 2)
    private BigDecimal fixedPrice;

    @Column(precision = 12, scale = 2)
    private BigDecimal estimatedMinPrice;

    @Column(precision = 12, scale = 2)
    private BigDecimal estimatedMaxPrice;

    @Column
    private String currency;

    @Column
    private Integer estimatedLeadTimeDays;

    @Column(nullable = false)
    private boolean published = true;

    @Column(nullable = false)
    private boolean deleted = false;
}
