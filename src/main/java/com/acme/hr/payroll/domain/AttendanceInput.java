package com.acme.hr.payroll.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Approved timesheet totals received from Attendance.
 */
@Entity
@Table(name = "attendance_input", schema = "payroll")
public class AttendanceInput extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "timesheet_id", nullable = false, unique = true)
    private UUID timesheetId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "worked_minutes", nullable = false)
    private int workedMinutes;

    @Column(name = "overtime_minutes", nullable = false)
    private int overtimeMinutes;

    @Column(name = "absence_days", nullable = false, precision = 6, scale = 2)
    private BigDecimal absenceDays;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    protected AttendanceInput() {
    }

    public AttendanceInput(UUID timesheetId, UUID employeeId, LocalDate periodStart,
                           LocalDate periodEnd, int workedMinutes, int overtimeMinutes,
                           BigDecimal absenceDays, Instant receivedAt) {
        Objects.requireNonNull(timesheetId, "timesheetId");
        Objects.requireNonNull(employeeId, "employeeId");
        Objects.requireNonNull(periodStart, "periodStart");
        Objects.requireNonNull(periodEnd, "periodEnd");
        Objects.requireNonNull(absenceDays, "absenceDays");
        Objects.requireNonNull(receivedAt, "receivedAt");
        if (periodEnd.isBefore(periodStart)) {
            throw new IllegalArgumentException("periodEnd must not be before periodStart");
        }
        if (workedMinutes < 0 || overtimeMinutes < 0) {
            throw new IllegalArgumentException("minutes must not be negative");
        }
        this.id = UUID.randomUUID();
        this.timesheetId = timesheetId;
        this.employeeId = employeeId;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.workedMinutes = workedMinutes;
        this.overtimeMinutes = overtimeMinutes;
        this.absenceDays = absenceDays;
        this.receivedAt = receivedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTimesheetId() {
        return timesheetId;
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

    public int getWorkedMinutes() {
        return workedMinutes;
    }

    public int getOvertimeMinutes() {
        return overtimeMinutes;
    }

    public BigDecimal getAbsenceDays() {
        return absenceDays;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }
}
