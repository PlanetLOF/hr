package com.acme.hr.recruitment.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Public advertisement of a requisition.
 */
@Entity
@Table(name = "job_posting", schema = "recruitment")
public class JobPosting extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "requisition_id", nullable = false)
    private UUID requisitionId;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", length = 4000)
    private String description;

    @Column(name = "location_id")
    private UUID locationId;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    protected JobPosting() {
    }

    public JobPosting(UUID requisitionId, String title, String description, UUID locationId) {
        Objects.requireNonNull(requisitionId, "requisitionId");
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        this.id = UUID.randomUUID();
        this.requisitionId = requisitionId;
        this.title = title.trim();
        this.description = description;
        this.locationId = locationId;
    }

    public void publish(Instant at) {
        if (publishedAt != null) {
            throw new IllegalStateException("Posting is already published");
        }
        this.publishedAt = at;
    }

    public void close(Instant at) {
        if (publishedAt == null) {
            throw new IllegalStateException("Posting is not published");
        }
        if (closedAt != null) {
            throw new IllegalStateException("Posting is already closed");
        }
        this.closedAt = at;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRequisitionId() {
        return requisitionId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public UUID getLocationId() {
        return locationId;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }
}
