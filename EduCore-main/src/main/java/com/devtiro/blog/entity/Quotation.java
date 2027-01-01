package com.devtiro.blog.entity;

import com.devtiro.blog.enums.QuotationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "quotations")
public class Quotation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private CustomerRequest request;

    @Column(nullable = false)
    private String quotationNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuotationStatus status;

    @Column
    private LocalDate validUntil;

    @Column(precision = 12, scale = 2)
    private BigDecimal designFee;

    @Column(precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(precision = 12, scale = 2)
    private BigDecimal total;

    @Column
    private String currency;

    @Column(columnDefinition = "TEXT")
    private String termsEn;

    @Column(columnDefinition = "TEXT")
    private String termsAr;

    @Column
    private String pdfFilePath;
}
