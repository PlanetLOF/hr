package com.acme.hr.employees.api;

import com.acme.hr.shared.id.EmployeeId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Published when an employee's organizational assignment changes.
 * Time Off rebuilds the approver chain; Payroll updates the cost center.
 */
public record AssignmentChanged(
        EmployeeId employeeId,
        UUID orgUnitId,
        UUID positionId,
        UUID managerId,
        LocalDate validFrom,
        Instant occurredAt) {
}
