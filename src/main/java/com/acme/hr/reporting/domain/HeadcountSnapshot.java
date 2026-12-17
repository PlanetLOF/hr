package com.acme.hr.reporting.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Daily headcount snapshot, refreshed whenever an employee is hired
 * or terminated.
 */
@Entity
@Table(name = "headcount_snapshot", schema = "reporting")
public class HeadcountSnapshot extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "as_of_date", nullable = false, unique = true)
    private LocalDate asOfDate;

    @Column(name = "active_count", nullable = false)
    private int activeCount;

    protected HeadcountSnapshot() {
    }

    public HeadcountSnapshot(LocalDate asOfDate, int activeCount) {
        Objects.requireNonNull(asOfDate, "asOfDate");
        if (activeCount < 0) {
            throw new IllegalArgumentException("activeCount must not be negative");
        }
        this.id = UUID.randomUUID();
        this.asOfDate = asOfDate;
        this.activeCount = activeCount;
    }

    public void updateCount(int activeCount) {
        if (activeCount < 0) {
            throw new IllegalArgumentException("activeCount must not be negative");
        }
        this.activeCount = activeCount;
    }

    public UUID getId() {
        return id;
    }

    public LocalDate getAsOfDate() {
        return asOfDate;
    }

    public int getActiveCount() {
        return activeCount;
    }
}
