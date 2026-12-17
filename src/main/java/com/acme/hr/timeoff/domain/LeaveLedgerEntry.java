package com.acme.hr.timeoff.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Append-only balance movement. A balance is the sum of entries for
 * an employee and leave type; nothing is ever updated or deleted.
 */
@Entity
@Table(name = "leave_ledger_entry", schema = "time_off")
public class LeaveLedgerEntry {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "leave_type_id", nullable = false)
    private UUID leaveTypeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false, length = 20)
    private LedgerEntryType entryType;

    @Column(name = "days", nullable = false, precision = 6, scale = 2)
    private BigDecimal days;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "reference", length = 100)
    private String reference;

    @Column(name = "note", length = 500)
    private String note;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected LeaveLedgerEntry() {
    }

    public LeaveLedgerEntry(UUID employeeId, UUID leaveTypeId, LedgerEntryType entryType,
                            BigDecimal days, LocalDate effectiveDate, String reference, String note) {
        Objects.requireNonNull(employeeId, "employeeId");
        Objects.requireNonNull(leaveTypeId, "leaveTypeId");
        Objects.requireNonNull(entryType, "entryType");
        Objects.requireNonNull(days, "days");
        Objects.requireNonNull(effectiveDate, "effectiveDate");
        if (days.signum() == 0) {
            throw new IllegalArgumentException("days must not be zero");
        }
        if ((entryType == LedgerEntryType.ACCRUAL || entryType == LedgerEntryType.CARRYOVER)
                && days.signum() < 0) {
            throw new IllegalArgumentException(entryType + " must be positive");
        }
        if ((entryType == LedgerEntryType.USAGE || entryType == LedgerEntryType.EXPIRY)
                && days.signum() > 0) {
            throw new IllegalArgumentException(entryType + " must be negative");
        }
        this.id = UUID.randomUUID();
        this.employeeId = employeeId;
        this.leaveTypeId = leaveTypeId;
        this.entryType = entryType;
        this.days = days;
        this.effectiveDate = effectiveDate;
        this.reference = reference;
        this.note = note;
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

    public LedgerEntryType getEntryType() {
        return entryType;
    }

    public BigDecimal getDays() {
        return days;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public String getReference() {
        return reference;
    }

    public String getNote() {
        return note;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
