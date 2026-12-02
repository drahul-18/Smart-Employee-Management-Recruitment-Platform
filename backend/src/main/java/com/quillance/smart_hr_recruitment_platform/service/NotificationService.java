package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.entity.NotificationItem;
import com.quillance.smart_hr_recruitment_platform.repository.NotificationItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationItemRepository notificationRepository;

    @Transactional
    public NotificationItem notifyUser(String recipientEmail, String title, String message, String category) {
        NotificationItem item = NotificationItem.builder()
                .recipientEmail(recipientEmail.toLowerCase().trim())
                .title(title)
                .message(message)
                .category(category)
                .readFlag(false)
                .build();
        return notificationRepository.save(item);
    }

    public List<NotificationItem> getMyNotifications(String email) {
        return notificationRepository.findByRecipientEmailOrderByCreatedAtDesc(email.toLowerCase().trim());
    }

    @Transactional
    public NotificationItem markAsRead(Long id, String email) {
        NotificationItem item = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!item.getRecipientEmail().equalsIgnoreCase(email)) {
            throw new IllegalArgumentException("Access denied to this notification");
        }
        item.setReadFlag(true);
        return notificationRepository.save(item);
    }
}