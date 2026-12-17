package com.acme.hr.notification.internal;

import com.acme.hr.notification.domain.Notification;
import com.acme.hr.notification.persistence.NotificationRepository;
import com.acme.hr.shared.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    public Notification create(UUID recipientEmployeeId, String title, String body,
                               String reference) {
        return notifications.findByReference(reference)
                .orElseGet(() -> notifications.save(new Notification(
                        recipientEmployeeId, title, body, reference)));
    }

    @Transactional(readOnly = true)
    public List<Notification> forEmployee(UUID employeeId) {
        return notifications.findByRecipientEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    public Notification markRead(UUID notificationId) {
        Notification notification = notifications.findById(notificationId)
                .orElseThrow(() -> NotFoundException.of("Notification", notificationId));
        notification.markRead(Instant.now());
        return notification;
    }
}
