package com.devtiro.blog.service;

import com.devtiro.blog.dto.audit.AuditLogResponse;
import com.devtiro.blog.dto.audit.AuditLogCreateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuditLogService {
    AuditLogResponse record(AuditLogCreateRequest request);
    Page<AuditLogResponse> getAll(Pageable pageable);
    Page<AuditLogResponse> getByAdmin(Long adminId, Pageable pageable);
}
