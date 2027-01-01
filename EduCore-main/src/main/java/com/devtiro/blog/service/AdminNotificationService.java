package com.devtiro.blog.service;

import com.devtiro.blog.dto.notification.AdminNotificationResponse;
import com.devtiro.blog.dto.notification.AdminNotificationCreateRequest;
import com.devtiro.blog.dto.notification.AdminNotificationUpdateRequest;

import java.util.List;

public interface AdminNotificationService {
    AdminNotificationResponse create(AdminNotificationCreateRequest request);
    List<AdminNotificationResponse> getForAdmin(Long adminId, boolean unreadOnly);
    AdminNotificationResponse update(Long notificationId, AdminNotificationUpdateRequest request, Long adminId);
}
