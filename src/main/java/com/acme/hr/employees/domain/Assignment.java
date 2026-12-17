package com.acme.hr.employees.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Effective-dated organizational placement of an employee.
 */
@Entity
@Table(name = "assignment", schema = "employees")
public class Assignment extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "org_unit_id")
    private UUID orgUnitId;

    @Column(name = "position_id")
    private UUID positionId;

    @Column(name = "manager_id")
    private UUID managerId;

    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    protected Assignment() {
    }

    Assignment(Employee employee, UUID orgUnitId, UUID positionId, UUID managerId, LocalDate validFrom) {
        Objects.requireNonNull(employee, "employee");
        Objects.requireNonNull(validFrom, "validFrom");
        this.id = UUID.randomUUID();
        this.employee = employee;
        this.orgUnitId = orgUnitId;
        this.positionId = positionId;
        this.managerId = managerId;
        this.validFrom = validFrom;
    }

    void close(LocalDate validTo) {
        Objects.requireNonNull(validTo, "validTo");
        if (validTo.isBefore(validFrom)) {
            throw new IllegalArgumentException(
                    "Assignment end %s is before start %s".formatted(validTo, validFrom));
        }
        if (this.validTo != null && !validTo.isAfter(this.validTo)) {
            throw new IllegalStateException("Assignment is already closed on %s".formatted(this.validTo));
        }
        this.validTo = validTo;
    }

    public boolean isActiveOn(LocalDate date) {
        return !date.isBefore(validFrom) && (validTo == null || !date.isAfter(validTo));
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrgUnitId() {
        return orgUnitId;
    }

    public UUID getPositionId() {
        return positionId;
    }

    public UUID getManagerId() {
        return managerId;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }
}
