package com.acme.hr.payroll.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "payslip_line", schema = "payroll")
public class PayslipLine {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payslip_id", nullable = false)
    private Payslip payslip;

    @Enumerated(EnumType.STRING)
    @Column(name = "component", nullable = false, length = 32)
    private PayrollComponent component;

    @Column(name = "description", nullable = false, length = 255)
    private String description;

    @Column(name = "amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected PayslipLine() {
    }

    PayslipLine(Payslip payslip, PayrollComponent component, String description, BigDecimal amount) {
        Objects.requireNonNull(payslip, "payslip");
        Objects.requireNonNull(component, "component");
        Objects.requireNonNull(amount, "amount");
        this.id = UUID.randomUUID();
        this.payslip = payslip;
        this.component = component;
        this.description = description;
        this.amount = amount;
    }

    public UUID getId() {
        return id;
    }

    public PayrollComponent getComponent() {
        return component;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
