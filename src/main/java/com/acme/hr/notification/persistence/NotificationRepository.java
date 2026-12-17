package com.acme.hr.notification.persistence;

import com.acme.hr.notification.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Optional<Notification> findByReference(String reference);

    List<Notification> findByRecipientEmployeeIdOrderByCreatedAtDesc(UUID recipientEmployeeId);
}
