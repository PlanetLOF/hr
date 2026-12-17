package com.acme.hr.payroll.domain;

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
 * Effective-dated base salary for an employee.
 */
@Entity
@Table(name = "compensation", schema = "payroll")
public class Compensation extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "base_salary", nullable = false, precision = 14, scale = 2)
    private BigDecimal baseSalary;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    protected Compensation() {
    }

    public Compensation(UUID employeeId, BigDecimal baseSalary, String currency,
                        LocalDate effectiveFrom) {
        Objects.requireNonNull(employeeId, "employeeId");
        Objects.requireNonNull(baseSalary, "baseSalary");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(effectiveFrom, "effectiveFrom");
        if (baseSalary.signum() < 0) {
            throw new IllegalArgumentException("baseSalary must not be negative");
        }
        this.id = UUID.randomUUID();
        this.employeeId = employeeId;
        this.baseSalary = baseSalary;
        this.currency = currency;
        this.effectiveFrom = effectiveFrom;
    }

    public void close(LocalDate effectiveTo) {
        Objects.requireNonNull(effectiveTo, "effectiveTo");
        if (effectiveTo.isBefore(effectiveFrom)) {
            throw new IllegalArgumentException(
                    "effectiveTo %s is before effectiveFrom %s".formatted(effectiveTo, effectiveFrom));
        }
        if (this.effectiveTo != null && !effectiveTo.isAfter(this.effectiveTo)) {
            throw new IllegalStateException("Compensation is already closed on %s".formatted(this.effectiveTo));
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

    public BigDecimal getBaseSalary() {
        return baseSalary;
    }

    public String getCurrency() {
        return currency;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }
}
