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
 * Net payroll cost of one approved pay run.
 */
@Entity
@Table(name = "payroll_cost", schema = "reporting")
public class PayrollCost extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "pay_run_id", nullable = false, unique = true)
    private UUID payRunId;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "payslip_count", nullable = false)
    private int payslipCount;

    @Column(name = "total_net", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalNet;

    protected PayrollCost() {
    }

    public PayrollCost(UUID payRunId, LocalDate periodStart, LocalDate periodEnd,
                       int payslipCount, BigDecimal totalNet) {
        Objects.requireNonNull(payRunId, "payRunId");
        Objects.requireNonNull(periodStart, "periodStart");
        Objects.requireNonNull(periodEnd, "periodEnd");
        Objects.requireNonNull(totalNet, "totalNet");
        this.id = UUID.randomUUID();
        this.payRunId = payRunId;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.payslipCount = payslipCount;
        this.totalNet = totalNet;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPayRunId() {
        return payRunId;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public int getPayslipCount() {
        return payslipCount;
    }

    public BigDecimal getTotalNet() {
        return totalNet;
    }
}
