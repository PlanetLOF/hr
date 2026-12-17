package com.acme.hr.notification.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * In-app notification for one employee. The unique reference makes
 * creation idempotent under event redelivery.
 */
@Entity
@Table(name = "notification", schema = "notification")
public class Notification extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "recipient_employee_id", nullable = false)
    private UUID recipientEmployeeId;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "body", nullable = false, length = 2000)
    private String body;

    @Column(name = "reference", nullable = false, unique = true, length = 100)
    private String reference;

    @Column(name = "read_at")
    private Instant readAt;

    protected Notification() {
    }

    public Notification(UUID recipientEmployeeId, String title, String body, String reference) {
        Objects.requireNonNull(recipientEmployeeId, "recipientEmployeeId");
        Objects.requireNonNull(reference, "reference");
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("body must not be blank");
        }
        this.id = UUID.randomUUID();
        this.recipientEmployeeId = recipientEmployeeId;
        this.title = title;
        this.body = body;
        this.reference = reference;
    }

    public void markRead(Instant at) {
        if (readAt == null) {
            readAt = at;
        }
    }

    public boolean isRead() {
        return readAt != null;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRecipientEmployeeId() {
        return recipientEmployeeId;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public String getReference() {
        return reference;
    }

    public Instant getReadAt() {
        return readAt;
    }
}
