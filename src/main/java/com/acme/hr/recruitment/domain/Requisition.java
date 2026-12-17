package com.acme.hr.recruitment.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.Objects;
import java.util.UUID;

/**
 * Approved headcount request for a position.
 */
@Entity
@Table(name = "requisition", schema = "recruitment")
public class Requisition extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "org_unit_id")
    private UUID orgUnitId;

    @Column(name = "position_id")
    private UUID positionId;

    @Column(name = "openings", nullable = false)
    private int openings;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RequisitionStatus status;

    @Column(name = "description", length = 2000)
    private String description;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected Requisition() {
    }

    public Requisition(String title, UUID orgUnitId, UUID positionId, int openings,
                       String description) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (openings <= 0) {
            throw new IllegalArgumentException("openings must be positive");
        }
        this.id = UUID.randomUUID();
        this.title = title.trim();
        this.orgUnitId = orgUnitId;
        this.positionId = positionId;
        this.openings = openings;
        this.description = description;
        this.status = RequisitionStatus.DRAFT;
    }

    public void open() {
        if (status == RequisitionStatus.OPEN) {
            throw new IllegalStateException("Requisition is already open");
        }
        if (status == RequisitionStatus.CLOSED) {
            throw new IllegalStateException("Requisition is closed");
        }
        this.status = RequisitionStatus.OPEN;
    }

    public void hold() {
        if (status != RequisitionStatus.OPEN) {
            throw new IllegalStateException("Only an open requisition can be put on hold");
        }
        this.status = RequisitionStatus.ON_HOLD;
    }

    public void close() {
        if (status == RequisitionStatus.CLOSED) {
            throw new IllegalStateException("Requisition is already closed");
        }
        this.status = RequisitionStatus.CLOSED;
    }

    public boolean isOpen() {
        return status == RequisitionStatus.OPEN;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public UUID getOrgUnitId() {
        return orgUnitId;
    }

    public UUID getPositionId() {
        return positionId;
    }

    public int getOpenings() {
        return openings;
    }

    public RequisitionStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Requisition requisition && Objects.equals(id, requisition.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
