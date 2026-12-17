package com.acme.hr.reporting.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * One approved time-off request in the leave-usage read model.
 * Kept after cancellation so event redelivery stays idempotent.
 */
@Entity
@Table(name = "leave_usage_entry", schema = "reporting")
public class LeaveUsageEntry extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "request_id", nullable = false, unique = true)
    private UUID requestId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "leave_type_id", nullable = false)
    private UUID leaveTypeId;

    @Column(name = "month_start", nullable = false)
    private LocalDate monthStart;

    @Column(name = "days", nullable = false, precision = 8, scale = 2)
    private BigDecimal days;

    @Column(name = "cancelled", nullable = false)
    private boolean cancelled;

    protected LeaveUsageEntry() {
    }

    public LeaveUsageEntry(UUID requestId, UUID employeeId, UUID leaveTypeId,
                           LocalDate monthStart, BigDecimal days) {
        Objects.requireNonNull(requestId, "requestId");
        Objects.requireNonNull(employeeId, "employeeId");
        Objects.requireNonNull(leaveTypeId, "leaveTypeId");
        Objects.requireNonNull(monthStart, "monthStart");
        Objects.requireNonNull(days, "days");
        this.id = UUID.randomUUID();
        this.requestId = requestId;
        this.employeeId = employeeId;
        this.leaveTypeId = leaveTypeId;
        this.monthStart = monthStart;
        this.days = days;
    }

    public void cancel() {
        this.cancelled = true;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRequestId() {
        return requestId;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public UUID getLeaveTypeId() {
        return leaveTypeId;
    }

    public LocalDate getMonthStart() {
        return monthStart;
    }

    public BigDecimal getDays() {
        return days;
    }

    public boolean isCancelled() {
        return cancelled;
    }
}
