package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.audit.AuditLogResponse;
import com.devtiro.blog.dto.audit.AuditLogCreateRequest;
import com.devtiro.blog.entity.AuditLog;
import com.devtiro.blog.repository.AdminUserRepository;
import com.devtiro.blog.repository.AuditLogRepository;
import com.devtiro.blog.service.AuditLogService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuditLogServiceImpl implements AuditLogService {
    private final AuditLogRepository logs;
    private final AdminUserRepository admins;
    private final ServiceMapper mapper;

    public AuditLogServiceImpl(AuditLogRepository logs, AdminUserRepository admins, ServiceMapper mapper) {
        this.logs = logs;
        this.admins = admins;
        this.mapper = mapper;
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Transactional
    public AuditLogResponse record(AuditLogCreateRequest request) {
        AuditLog log = new AuditLog();
        if (request.adminId() != null) {
            log.setAdmin(admins.findById(request.adminId())
                    .orElseThrow(() -> new EntityNotFoundException("Admin user not found: " + request.adminId())));
        }
        log.setAction(request.action()); log.setEntityType(request.entityType());
        log.setEntityId(request.entityId()); log.setDetails(request.details()); log.setIpAddress(request.ipAddress());
        return mapper.audit(logs.save(log));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Page<AuditLogResponse> getAll(Pageable pageable) {
        return logs.findAllByOrderByCreatedAtDesc(pageable).map(mapper::audit);
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Page<AuditLogResponse> getByAdmin(Long adminId, Pageable pageable) {
        return logs.findByAdminIdOrderByCreatedAtDesc(adminId, pageable).map(mapper::audit);
    }
}
