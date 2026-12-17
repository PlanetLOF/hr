package com.acme.hr.recruitment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "interview", schema = "recruitment")
public class Interview {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "application_id", nullable = false)
    private UUID applicationId;

    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt;

    @Column(name = "interviewer", nullable = false, length = 255)
    private String interviewer;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode", nullable = false, length = 20)
    private InterviewMode mode;

    @Column(name = "notes", length = 1000)
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Interview() {
    }

    public Interview(UUID applicationId, Instant scheduledAt, String interviewer,
                     InterviewMode mode, String notes) {
        Objects.requireNonNull(applicationId, "applicationId");
        Objects.requireNonNull(scheduledAt, "scheduledAt");
        Objects.requireNonNull(mode, "mode");
        if (interviewer == null || interviewer.isBlank()) {
            throw new IllegalArgumentException("interviewer must not be blank");
        }
        this.id = UUID.randomUUID();
        this.applicationId = applicationId;
        this.scheduledAt = scheduledAt;
        this.interviewer = interviewer.trim();
        this.mode = mode;
        this.notes = notes;
    }

    public UUID getId() {
        return id;
    }

    public UUID getApplicationId() {
        return applicationId;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }

    public String getInterviewer() {
        return interviewer;
    }

    public InterviewMode getMode() {
        return mode;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
