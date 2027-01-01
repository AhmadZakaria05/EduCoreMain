package com.devtiro.blog.controller;

import com.devtiro.blog.dto.admin.AdminUserResponse;
import com.devtiro.blog.dto.notification.AdminNotificationResponse;
import com.devtiro.blog.dto.notification.AdminNotificationUpdateRequest;
import com.devtiro.blog.service.AdminNotificationService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/notifications")
public class AdminNotificationController {
    private final AdminNotificationService notifications;

    public AdminNotificationController(AdminNotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    public List<AdminNotificationResponse> getForCurrentAdmin(
            @AuthenticationPrincipal AdminUserResponse admin,
            @RequestParam(defaultValue = "false") boolean unreadOnly) {
        return notifications.getForAdmin(admin.id(), unreadOnly);
    }

    @PatchMapping("/{notificationId}")
    public AdminNotificationResponse update(@PathVariable Long notificationId,
                                             @Valid @RequestBody AdminNotificationUpdateRequest request,
                                             @AuthenticationPrincipal AdminUserResponse admin) {
        return notifications.update(notificationId, request, admin.id());
    }
}
