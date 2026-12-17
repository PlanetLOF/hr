package com.acme.hr.recruitment.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A candidate's application to a requisition, moving through the
 * hiring pipeline.
 */
@Entity
@Table(name = "application", schema = "recruitment")
public class Application extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "candidate_id", nullable = false)
    private UUID candidateId;

    @Column(name = "requisition_id", nullable = false)
    private UUID requisitionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "stage", nullable = false, length = 20)
    private ApplicationStage stage;

    @Column(name = "applied_at", nullable = false)
    private Instant appliedAt;

    @Column(name = "stage_changed_at")
    private Instant stageChangedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected Application() {
    }

    public static Application apply(UUID candidateId, UUID requisitionId, Instant now) {
        Objects.requireNonNull(candidateId, "candidateId");
        Objects.requireNonNull(requisitionId, "requisitionId");
        Application application = new Application();
        application.id = UUID.randomUUID();
        application.candidateId = candidateId;
        application.requisitionId = requisitionId;
        application.stage = ApplicationStage.APPLIED;
        application.appliedAt = now;
        return application;
    }

    public void moveTo(ApplicationStage target, Instant now) {
        Objects.requireNonNull(target, "target");
        if (!stage.canTransitionTo(target)) {
            throw new IllegalStateException(
                    "Cannot move application from %s to %s".formatted(stage, target));
        }
        this.stage = target;
        this.stageChangedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCandidateId() {
        return candidateId;
    }

    public UUID getRequisitionId() {
        return requisitionId;
    }

    public ApplicationStage getStage() {
        return stage;
    }

    public Instant getAppliedAt() {
        return appliedAt;
    }

    public Instant getStageChangedAt() {
        return stageChangedAt;
    }
}
