package com.devtiro.blog.entity;

import com.devtiro.blog.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "request_status_history")
public class RequestStatusHistory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private CustomerRequest request;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acting_admin_id")
    private AdminUser actingAdmin;

    @Column(columnDefinition = "TEXT")
    private String internalNote;

    @Column(columnDefinition = "TEXT")
    private String clientFacingNote;
}
