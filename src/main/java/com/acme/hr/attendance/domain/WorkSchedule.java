package com.acme.hr.attendance.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Effective-dated daily working time for one employee.
 */
@Entity
@Table(name = "work_schedule", schema = "attendance")
public class WorkSchedule extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "daily_minutes", nullable = false)
    private int dailyMinutes;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    protected WorkSchedule() {
    }

    public WorkSchedule(UUID employeeId, int dailyMinutes, LocalDate effectiveFrom) {
        Objects.requireNonNull(employeeId, "employeeId");
        Objects.requireNonNull(effectiveFrom, "effectiveFrom");
        if (dailyMinutes <= 0 || dailyMinutes > 24 * 60) {
            throw new IllegalArgumentException("dailyMinutes must be between 1 and 1440");
        }
        this.id = UUID.randomUUID();
        this.employeeId = employeeId;
        this.dailyMinutes = dailyMinutes;
        this.effectiveFrom = effectiveFrom;
    }

    public void close(LocalDate effectiveTo) {
        Objects.requireNonNull(effectiveTo, "effectiveTo");
        if (effectiveTo.isBefore(effectiveFrom)) {
            throw new IllegalArgumentException(
                    "effectiveTo %s is before effectiveFrom %s".formatted(effectiveTo, effectiveFrom));
        }
        if (this.effectiveTo != null && !effectiveTo.isAfter(this.effectiveTo)) {
            throw new IllegalStateException("Schedule is already closed on %s".formatted(this.effectiveTo));
        }
        this.effectiveTo = effectiveTo;
    }

    public boolean isActiveOn(LocalDate date) {
        return !date.isBefore(effectiveFrom) && (effectiveTo == null || !date.isAfter(effectiveTo));
    }

    public UUID getId() {
        return id;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public int getDailyMinutes() {
        return dailyMinutes;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }
}
