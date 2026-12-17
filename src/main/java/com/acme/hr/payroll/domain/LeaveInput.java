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
 * Approved leave received from Time Off. Kept after cancellation
 * (marked cancelled) so the history stays auditable.
 */
@Entity
@Table(name = "leave_input", schema = "payroll")
public class LeaveInput extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "request_id", nullable = false, unique = true)
    private UUID requestId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "days", nullable = false, precision = 6, scale = 2)
    private BigDecimal days;

    @Column(name = "paid", nullable = false)
    private boolean paid;

    @Column(name = "cancelled", nullable = false)
    private boolean cancelled;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    protected LeaveInput() {
    }

    public LeaveInput(UUID requestId, UUID employeeId, LocalDate startDate, LocalDate endDate,
                      BigDecimal days, boolean paid, Instant receivedAt) {
        Objects.requireNonNull(requestId, "requestId");
        Objects.requireNonNull(employeeId, "employeeId");
        Objects.requireNonNull(startDate, "startDate");
        Objects.requireNonNull(endDate, "endDate");
        Objects.requireNonNull(days, "days");
        Objects.requireNonNull(receivedAt, "receivedAt");
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate must not be before startDate");
        }
        this.id = UUID.randomUUID();
        this.requestId = requestId;
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.days = days;
        this.paid = paid;
        this.receivedAt = receivedAt;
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public BigDecimal getDays() {
        return days;
    }

    public boolean isPaid() {
        return paid;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }
}
