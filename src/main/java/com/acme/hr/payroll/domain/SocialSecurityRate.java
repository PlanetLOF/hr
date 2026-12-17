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
 * Effective-dated social security contribution rates and wage ceiling.
 */
@Entity
@Table(name = "social_security_rate", schema = "payroll")
public class SocialSecurityRate extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "effective_from", nullable = false, unique = true)
    private LocalDate effectiveFrom;

    @Column(name = "employee_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal employeeRate;

    @Column(name = "employer_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal employerRate;

    @Column(name = "wage_ceiling", nullable = false, precision = 14, scale = 2)
    private BigDecimal wageCeiling;

    protected SocialSecurityRate() {
    }

    public SocialSecurityRate(LocalDate effectiveFrom, BigDecimal employeeRate,
                              BigDecimal employerRate, BigDecimal wageCeiling) {
        Objects.requireNonNull(effectiveFrom, "effectiveFrom");
        Objects.requireNonNull(employeeRate, "employeeRate");
        Objects.requireNonNull(employerRate, "employerRate");
        Objects.requireNonNull(wageCeiling, "wageCeiling");
        if (employeeRate.signum() < 0 || employeeRate.compareTo(BigDecimal.ONE) > 0
                || employerRate.signum() < 0 || employerRate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("rates must be between 0 and 1");
        }
        if (wageCeiling.signum() < 0) {
            throw new IllegalArgumentException("wageCeiling must not be negative");
        }
        this.id = UUID.randomUUID();
        this.effectiveFrom = effectiveFrom;
        this.employeeRate = employeeRate;
        this.employerRate = employerRate;
        this.wageCeiling = wageCeiling;
    }

    public UUID getId() {
        return id;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public BigDecimal getEmployeeRate() {
        return employeeRate;
    }

    public BigDecimal getEmployerRate() {
        return employerRate;
    }

    public BigDecimal getWageCeiling() {
        return wageCeiling;
    }
}
