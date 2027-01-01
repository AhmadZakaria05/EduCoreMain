package com.devtiro.blog.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "faqs")
public class Faq extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String questionEn;

    @Column(nullable = false)
    private String questionAr;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String answerEn;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String answerAr;

    @Column(nullable = false)
    private int displayOrder = 0;

    @Column(nullable = false)
    private boolean published = true;
}
