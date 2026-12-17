package com.acme.hr.notification.web;

import com.acme.hr.notification.domain.Notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationView(UUID id, UUID recipientEmployeeId, String title, String body,
                               boolean read, Instant readAt, Instant createdAt) {

    public static NotificationView from(Notification notification) {
        return new NotificationView(notification.getId(),
                notification.getRecipientEmployeeId(), notification.getTitle(),
                notification.getBody(), notification.isRead(), notification.getReadAt(),
                notification.getCreatedAt());
    }
}
