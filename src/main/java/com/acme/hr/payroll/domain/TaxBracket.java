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
 * One band of the progressive annual personal income tax schedule.
 * The whole schedule is effective-dated; the calculator uses the
 * latest schedule effective at the pay period end.
 */
@Entity
@Table(name = "tax_bracket", schema = "payroll")
public class TaxBracket extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "lower_bound", nullable = false, precision = 14, scale = 2)
    private BigDecimal lowerBound;

    @Column(name = "upper_bound", precision = 14, scale = 2)
    private BigDecimal upperBound;

    @Column(name = "rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal rate;

    protected TaxBracket() {
    }

    public TaxBracket(LocalDate effectiveFrom, BigDecimal lowerBound, BigDecimal upperBound,
                      BigDecimal rate) {
        Objects.requireNonNull(effectiveFrom, "effectiveFrom");
        Objects.requireNonNull(lowerBound, "lowerBound");
        Objects.requireNonNull(rate, "rate");
        if (lowerBound.signum() < 0) {
            throw new IllegalArgumentException("lowerBound must not be negative");
        }
        if (upperBound != null && upperBound.compareTo(lowerBound) <= 0) {
            throw new IllegalArgumentException("upperBound must be greater than lowerBound");
        }
        if (rate.signum() < 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("rate must be between 0 and 1");
        }
        this.id = UUID.randomUUID();
        this.effectiveFrom = effectiveFrom;
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.rate = rate;
    }

    public boolean covers(BigDecimal taxable) {
        return taxable.compareTo(lowerBound) > 0 && (upperBound == null || taxable.compareTo(upperBound) <= 0);
    }

    public UUID getId() {
        return id;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public BigDecimal getLowerBound() {
        return lowerBound;
    }

    public BigDecimal getUpperBound() {
        return upperBound;
    }

    public BigDecimal getRate() {
        return rate;
    }
}
