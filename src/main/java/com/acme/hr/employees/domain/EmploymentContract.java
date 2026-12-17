package com.acme.hr.employees.domain;

import com.acme.hr.employees.api.ContractType;
import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Effective-dated employment contract.
 */
@Entity
@Table(name = "employment_contract", schema = "employees")
public class EmploymentContract extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private ContractType type;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "weekly_hours", nullable = false, precision = 5, scale = 2)
    private BigDecimal weeklyHours;

    protected EmploymentContract() {
    }

    EmploymentContract(Employee employee, ContractType type, LocalDate startDate,
                        LocalDate endDate, BigDecimal weeklyHours) {
        Objects.requireNonNull(employee, "employee");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(startDate, "startDate");
        Objects.requireNonNull(weeklyHours, "weeklyHours");
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "Contract end date %s is before start date %s".formatted(endDate, startDate));
        }
        if (weeklyHours.signum() <= 0) {
            throw new IllegalArgumentException("weeklyHours must be positive");
        }
        this.id = UUID.randomUUID();
        this.employee = employee;
        this.type = type;
        this.startDate = startDate;
        this.endDate = endDate;
        this.weeklyHours = weeklyHours;
    }

    public boolean isActiveOn(LocalDate date) {
        return !date.isBefore(startDate) && (endDate == null || !date.isAfter(endDate));
    }

    public UUID getId() {
        return id;
    }

    public ContractType getType() {
        return type;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public BigDecimal getWeeklyHours() {
        return weeklyHours;
    }
}
