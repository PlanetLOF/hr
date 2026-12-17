package com.acme.hr.employees.api;

import com.acme.hr.shared.id.EmployeeId;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Published when a new employee is created. Time Off opens balances,
 * Attendance creates the schedule and Payroll prepares compensation.
 */
public record EmployeeHired(
        EmployeeId employeeId,
        String employeeNumber,
        LocalDate hireDate,
        Instant occurredAt) {
}
