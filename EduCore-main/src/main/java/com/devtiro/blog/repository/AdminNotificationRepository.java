package com.devtiro.blog.repository;

import com.devtiro.blog.entity.AdminNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdminNotificationRepository extends JpaRepository<AdminNotification, Long> {

    List<AdminNotification> findByRecipientIdAndReadFalseOrderByCreatedAtDesc(Long recipientId);

    List<AdminNotification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);
}
