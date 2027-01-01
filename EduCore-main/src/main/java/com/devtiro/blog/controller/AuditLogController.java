package com.devtiro.blog.controller;

import com.devtiro.blog.dto.audit.AuditLogResponse;
import com.devtiro.blog.service.AuditLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/audit-logs")
public class AuditLogController {
    private final AuditLogService auditLogs;

    public AuditLogController(AuditLogService auditLogs) {
        this.auditLogs = auditLogs;
    }

    @GetMapping
    public Page<AuditLogResponse> getAll(Pageable pageable) {
        return auditLogs.getAll(pageable);
    }

    @GetMapping("/admins/{adminId}")
    public Page<AuditLogResponse> getByAdmin(@PathVariable Long adminId, Pageable pageable) {
        return auditLogs.getByAdmin(adminId, pageable);
    }
}
