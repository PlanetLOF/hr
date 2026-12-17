package com.acme.hr.timeoff.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * Configurable leave category (vacation, sick, maternity, unpaid, ...).
 */
@Entity
@Table(name = "leave_type", schema = "time_off")
public class LeaveType extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 32)
    private String code;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "paid", nullable = false)
    private boolean paid;

    @Column(name = "annual_entitlement_days", nullable = false, precision = 6, scale = 2)
    private BigDecimal annualEntitlementDays;

    @Column(name = "active", nullable = false)
    private boolean active;

    protected LeaveType() {
    }

    public LeaveType(String code, String name, boolean paid, BigDecimal annualEntitlementDays) {
        Objects.requireNonNull(annualEntitlementDays, "annualEntitlementDays");
        if (annualEntitlementDays.signum() < 0) {
            throw new IllegalArgumentException("annualEntitlementDays must not be negative");
        }
        this.id = UUID.randomUUID();
        this.code = requireText(code, "code");
        this.name = requireText(name, "name");
        this.paid = paid;
        this.annualEntitlementDays = annualEntitlementDays;
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public boolean isPaid() {
        return paid;
    }

    public BigDecimal getAnnualEntitlementDays() {
        return annualEntitlementDays;
    }

    public boolean isActive() {
        return active;
    }
}
