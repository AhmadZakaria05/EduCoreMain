package com.devtiro.blog.entity;

import com.devtiro.blog.enums.OptionType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "product_options")
public class ProductOption extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private String nameEn;

    @Column(nullable = false)
    private String nameAr;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OptionType type;

    @Column
    private String allowedValuesJson;

    @Column(precision = 12, scale = 2)
    private BigDecimal priceDelta;

    @Column(precision = 12, scale = 4)
    private BigDecimal priceMultiplier = BigDecimal.ONE;

    @Column(nullable = false)
    private boolean required = false;

    @Column(nullable = false)
    private int displayOrder = 0;
}
