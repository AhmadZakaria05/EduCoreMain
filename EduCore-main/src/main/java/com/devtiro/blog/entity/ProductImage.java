package com.devtiro.blog.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "product_images")
public class ProductImage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private String imageUrl;

    @Column
    private String altTextEn;

    @Column
    private String altTextAr;

    @Column(nullable = false)
    private boolean conceptualRender = false;

    @Column(nullable = false)
    private boolean primaryImage = false;

    @Column(nullable = false)
    private int displayOrder = 0;
}
