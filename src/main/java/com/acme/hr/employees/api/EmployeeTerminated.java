package com.acme.hr.employees.api;

import com.acme.hr.shared.id.EmployeeId;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Published when an employee is terminated. Consumers cancel future
 * leave, close timesheets and trigger the final payroll settlement.
 */
public record EmployeeTerminated(
        EmployeeId employeeId,
        LocalDate terminationDate,
        Instant occurredAt) {
}
