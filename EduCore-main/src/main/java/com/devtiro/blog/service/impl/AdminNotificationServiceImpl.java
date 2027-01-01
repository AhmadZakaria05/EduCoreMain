package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.notification.AdminNotificationResponse;
import com.devtiro.blog.dto.notification.AdminNotificationCreateRequest;
import com.devtiro.blog.dto.notification.AdminNotificationUpdateRequest;
import com.devtiro.blog.entity.AdminNotification;
import com.devtiro.blog.repository.AdminNotificationRepository;
import com.devtiro.blog.repository.AdminUserRepository;
import com.devtiro.blog.service.AdminNotificationService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AdminNotificationServiceImpl implements AdminNotificationService {
    private final AdminNotificationRepository notifications;
    private final AdminUserRepository admins;
    private final ServiceMapper mapper;

    public AdminNotificationServiceImpl(AdminNotificationRepository notifications,
                                        AdminUserRepository admins, ServiceMapper mapper) {
        this.notifications = notifications;
        this.admins = admins;
        this.mapper = mapper;
    }

    @Override
    public AdminNotificationResponse create(AdminNotificationCreateRequest request) {
        AdminNotification notification = new AdminNotification();
        notification.setTitle(request.title());
        notification.setMessage(request.message());
        notification.setLink(request.link());
        if (request.recipientId() != null) {
            notification.setRecipient(admins.findById(request.recipientId())
                    .orElseThrow(() -> new EntityNotFoundException("Admin user not found: " + request.recipientId())));
        }
        return mapper.notification(notifications.save(notification));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminNotificationResponse> getForAdmin(Long adminId, boolean unreadOnly) {
        if (!admins.existsById(adminId)) throw new EntityNotFoundException("Admin user not found: " + adminId);
        var result = unreadOnly
                ? notifications.findByRecipientIdAndReadFalseOrderByCreatedAtDesc(adminId)
                : notifications.findByRecipientIdOrderByCreatedAtDesc(adminId);
        return result.stream().map(mapper::notification).toList();
    }

    @Override
    public AdminNotificationResponse update(Long notificationId, AdminNotificationUpdateRequest request, Long adminId) {
        var notification = notifications.findById(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + notificationId));
        if (notification.getRecipient() == null || !notification.getRecipient().getId().equals(adminId))
            throw new EntityNotFoundException("Notification not found: " + notificationId);
        notification.setRead(request.read());
        return mapper.notification(notifications.save(notification));
    }
}
