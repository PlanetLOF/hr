package com.acme.hr.timeoff.domain;

import com.acme.hr.timeoff.api.TimeOffRequestStatus;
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
 * Request for leave. Approval consumes the balance ledger; cancellation
 * of an approved request returns it.
 */
@Entity
@Table(name = "time_off_request", schema = "time_off")
public class TimeOffRequest extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "leave_type_id", nullable = false)
    private UUID leaveTypeId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "days", nullable = false, precision = 6, scale = 2)
    private BigDecimal days;

    @Column(name = "reason", length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TimeOffRequestStatus status;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "decided_by", length = 100)
    private String decidedBy;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected TimeOffRequest() {
    }

    public static TimeOffRequest submit(UUID employeeId, UUID leaveTypeId, LocalDate startDate,
                                        LocalDate endDate, BigDecimal days, String reason, Instant now) {
        Objects.requireNonNull(employeeId, "employeeId");
        Objects.requireNonNull(leaveTypeId, "leaveTypeId");
        Objects.requireNonNull(startDate, "startDate");
        Objects.requireNonNull(endDate, "endDate");
        Objects.requireNonNull(days, "days");
        Objects.requireNonNull(now, "now");
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate must not be before startDate");
        }
        if (days.signum() <= 0) {
            throw new IllegalArgumentException("days must be positive");
        }
        TimeOffRequest request = new TimeOffRequest();
        request.id = UUID.randomUUID();
        request.employeeId = employeeId;
        request.leaveTypeId = leaveTypeId;
        request.startDate = startDate;
        request.endDate = endDate;
        request.days = days;
        request.reason = reason;
        request.status = TimeOffRequestStatus.SUBMITTED;
        request.requestedAt = now;
        return request;
    }

    public void approve(String approver, Instant at) {
        requireSubmitted();
        this.status = TimeOffRequestStatus.APPROVED;
        decide(approver, at);
    }

    public void reject(String approver, Instant at) {
        requireSubmitted();
        this.status = TimeOffRequestStatus.REJECTED;
        decide(approver, at);
    }

    /**
     * Cancels a submitted or approved request.
     *
     * @return true if the request had been approved, i.e. the consumed
     *         balance must be returned to the ledger
     */
    public boolean cancel(String actor, Instant at) {
        if (status == TimeOffRequestStatus.CANCELLED || status == TimeOffRequestStatus.REJECTED) {
            throw new IllegalStateException("Request %s is already %s".formatted(id, status));
        }
        boolean wasApproved = status == TimeOffRequestStatus.APPROVED;
        this.status = TimeOffRequestStatus.CANCELLED;
        decide(actor, at);
        return wasApproved;
    }

    private void decide(String actor, Instant at) {
        this.decidedBy = actor;
        this.decidedAt = at;
    }

    private void requireSubmitted() {
        if (status != TimeOffRequestStatus.SUBMITTED) {
            throw new IllegalStateException("Request %s is %s, not SUBMITTED".formatted(id, status));
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public UUID getLeaveTypeId() {
        return leaveTypeId;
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

    public String getReason() {
        return reason;
    }

    public TimeOffRequestStatus getStatus() {
        return status;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public String getDecidedBy() {
        return decidedBy;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }
}
