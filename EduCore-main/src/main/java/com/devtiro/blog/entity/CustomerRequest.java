package com.devtiro.blog.entity;

import com.devtiro.blog.enums.RequestStatus;
import com.devtiro.blog.enums.RequestType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "customer_requests", uniqueConstraints = @UniqueConstraint(columnNames = "reference_number"))
public class CustomerRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_number", nullable = false)
    private String referenceNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestType requestType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @Column(nullable = false)
    private String contactName;

    @Column
    private String contactEmail;

    @Column
    private String contactPhone;

    @Column
    private Integer quantity;

    @Column
    private LocalDate targetDeadline;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String selectedOptionsJson;

    @Column(columnDefinition = "TEXT")
    private String technicalBrief;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_admin_id")
    private AdminUser assignedAdmin;

    @Column(nullable = false)
    private boolean privacyConsent = false;

    @Column
    private String sourcePage;
}
