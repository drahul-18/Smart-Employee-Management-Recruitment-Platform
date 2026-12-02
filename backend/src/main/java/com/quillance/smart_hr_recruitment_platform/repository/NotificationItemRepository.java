package com.quillance.smart_hr_recruitment_platform.repository;

import com.quillance.smart_hr_recruitment_platform.entity.NotificationItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationItemRepository extends JpaRepository<NotificationItem, Long> {
    List<NotificationItem> findByRecipientEmailOrderByCreatedAtDesc(String recipientEmail);
}