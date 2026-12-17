package com.acme.hr.payroll.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Calculated pay for one employee in one pay run.
 */
@Entity
@Table(name = "payslip", schema = "payroll")
public class Payslip extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "pay_run_id", nullable = false)
    private UUID payRunId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "gross_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal grossAmount;

    @Column(name = "deductions", nullable = false, precision = 14, scale = 2)
    private BigDecimal deductions;

    @Column(name = "net_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal netAmount;

    @Column(name = "employer_social_security", nullable = false, precision = 14, scale = 2)
    private BigDecimal employerSocialSecurity;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    @OneToMany(mappedBy = "payslip", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<PayslipLine> lines = new ArrayList<>();

    protected Payslip() {
    }

    public static Payslip fromDraft(UUID payRunId, UUID employeeId, String currency,
                                    PayslipDraft draft, Instant generatedAt) {
        Objects.requireNonNull(payRunId, "payRunId");
        Objects.requireNonNull(employeeId, "employeeId");
        Objects.requireNonNull(draft, "draft");
        Payslip payslip = new Payslip();
        payslip.id = UUID.randomUUID();
        payslip.payRunId = payRunId;
        payslip.employeeId = employeeId;
        payslip.currency = currency;
        payslip.grossAmount = draft.gross().amount();
        payslip.deductions = draft.deductions().amount();
        payslip.netAmount = draft.net().amount();
        payslip.employerSocialSecurity = draft.employerSocialSecurity().amount();
        payslip.generatedAt = generatedAt;
        draft.lines().forEach(line -> payslip.lines.add(
                new PayslipLine(payslip, line.component(), line.description(), line.amount().amount())));
        return payslip;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPayRunId() {
        return payRunId;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getGrossAmount() {
        return grossAmount;
    }

    public BigDecimal getDeductions() {
        return deductions;
    }

    public BigDecimal getNetAmount() {
        return netAmount;
    }

    public BigDecimal getEmployerSocialSecurity() {
        return employerSocialSecurity;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public List<PayslipLine> getLines() {
        return List.copyOf(lines);
    }
}
