package com.acme.hr.payroll.domain;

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
 * One payroll period. DRAFT → CALCULATED → APPROVED → PAID → CLOSED.
 * Once approved, payslips are official and the run is never
 * recalculated; corrections happen in an adjustment run.
 */
@Entity
@Table(name = "pay_run", schema = "payroll")
public class PayRun extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PayRunStatus status;

    @Column(name = "overtime_multiplier", nullable = false, precision = 4, scale = 2)
    private BigDecimal overtimeMultiplier;

    @Column(name = "calculated_at")
    private Instant calculatedAt;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected PayRun() {
    }

    public static PayRun open(LocalDate periodStart, LocalDate periodEnd,
                              BigDecimal overtimeMultiplier) {
        Objects.requireNonNull(periodStart, "periodStart");
        Objects.requireNonNull(periodEnd, "periodEnd");
        Objects.requireNonNull(overtimeMultiplier, "overtimeMultiplier");
        if (periodEnd.isBefore(periodStart)) {
            throw new IllegalArgumentException("periodEnd must not be before periodStart");
        }
        if (overtimeMultiplier.signum() <= 0) {
            throw new IllegalArgumentException("overtimeMultiplier must be positive");
        }
        PayRun run = new PayRun();
        run.id = UUID.randomUUID();
        run.periodStart = periodStart;
        run.periodEnd = periodEnd;
        run.overtimeMultiplier = overtimeMultiplier;
        run.status = PayRunStatus.DRAFT;
        return run;
    }

    public void markCalculated(Instant at) {
        if (status != PayRunStatus.DRAFT && status != PayRunStatus.CALCULATED) {
            throw new IllegalStateException("Pay run %s is %s and cannot be calculated".formatted(id, status));
        }
        this.status = PayRunStatus.CALCULATED;
        this.calculatedAt = at;
    }

    public void approve(String approver, Instant at) {
        if (status != PayRunStatus.CALCULATED) {
            throw new IllegalStateException("Pay run %s is %s, not CALCULATED".formatted(id, status));
        }
        Objects.requireNonNull(approver, "approver");
        this.status = PayRunStatus.APPROVED;
        this.approvedBy = approver;
        this.approvedAt = at;
    }

    public void markPaid(Instant at) {
        if (status != PayRunStatus.APPROVED) {
            throw new IllegalStateException("Pay run %s is %s, not APPROVED".formatted(id, status));
        }
        this.status = PayRunStatus.PAID;
        this.paidAt = at;
    }

    public void close(Instant at) {
        if (status != PayRunStatus.PAID) {
            throw new IllegalStateException("Pay run %s is %s, not PAID".formatted(id, status));
        }
        this.status = PayRunStatus.CLOSED;
        this.closedAt = at;
    }

    public UUID getId() {
        return id;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public PayRunStatus getStatus() {
        return status;
    }

    public BigDecimal getOvertimeMultiplier() {
        return overtimeMultiplier;
    }

    public Instant getCalculatedAt() {
        return calculatedAt;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public Instant getApprovedAt() {
        return approvedAt;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }
}
