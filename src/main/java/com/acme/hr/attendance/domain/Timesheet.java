package com.acme.hr.attendance.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregated worked time for one employee and period.
 * DRAFT → SUBMITTED → APPROVED.
 */
@Entity
@Table(name = "timesheet", schema = "attendance")
public class Timesheet extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TimesheetStatus status;

    @Column(name = "worked_minutes", nullable = false)
    private int workedMinutes;

    @Column(name = "scheduled_minutes", nullable = false)
    private int scheduledMinutes;

    @Column(name = "overtime_minutes", nullable = false)
    private int overtimeMinutes;

    @Column(name = "absence_days", nullable = false, precision = 6, scale = 2)
    private BigDecimal absenceDays;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected Timesheet() {
    }

    public static Timesheet create(UUID employeeId, LocalDate periodStart, LocalDate periodEnd,
                                   int workedMinutes, int scheduledMinutes, int overtimeMinutes,
                                   BigDecimal absenceDays) {
        Objects.requireNonNull(employeeId, "employeeId");
        Objects.requireNonNull(periodStart, "periodStart");
        Objects.requireNonNull(periodEnd, "periodEnd");
        Objects.requireNonNull(absenceDays, "absenceDays");
        if (periodEnd.isBefore(periodStart)) {
            throw new IllegalArgumentException("periodEnd must not be before periodStart");
        }
        if (workedMinutes < 0 || scheduledMinutes < 0 || overtimeMinutes < 0) {
            throw new IllegalArgumentException("minutes must not be negative");
        }
        Timesheet timesheet = new Timesheet();
        timesheet.id = UUID.randomUUID();
        timesheet.employeeId = employeeId;
        timesheet.periodStart = periodStart;
        timesheet.periodEnd = periodEnd;
        timesheet.status = TimesheetStatus.DRAFT;
        timesheet.workedMinutes = workedMinutes;
        timesheet.scheduledMinutes = scheduledMinutes;
        timesheet.overtimeMinutes = overtimeMinutes;
        timesheet.absenceDays = absenceDays;
        return timesheet;
    }

    public void submit(Instant at) {
        if (status != TimesheetStatus.DRAFT) {
            throw new IllegalStateException("Timesheet %s is %s, not DRAFT".formatted(id, status));
        }
        this.status = TimesheetStatus.SUBMITTED;
        this.submittedAt = at;
    }

    public void approve(String approver, Instant at) {
        if (status != TimesheetStatus.SUBMITTED) {
            throw new IllegalStateException("Timesheet %s is %s, not SUBMITTED".formatted(id, status));
        }
        Objects.requireNonNull(approver, "approver");
        this.status = TimesheetStatus.APPROVED;
        this.approvedBy = approver;
        this.approvedAt = at;
    }

    public UUID getId() {
        return id;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public TimesheetStatus getStatus() {
        return status;
    }

    public int getWorkedMinutes() {
        return workedMinutes;
    }

    public int getScheduledMinutes() {
        return scheduledMinutes;
    }

    public int getOvertimeMinutes() {
        return overtimeMinutes;
    }

    public BigDecimal getAbsenceDays() {
        return absenceDays;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public Instant getApprovedAt() {
        return approvedAt;
    }
}
