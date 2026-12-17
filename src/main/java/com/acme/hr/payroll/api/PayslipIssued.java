package com.acme.hr.payroll.api;

import com.acme.hr.shared.id.EmployeeId;
import com.acme.hr.shared.money.Money;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Published per payslip when a pay run is approved. Notifications
 * deliver the payslip to the employee.
 */
public record PayslipIssued(
        EmployeeId employeeId,
        UUID payslipId,
        UUID payRunId,
        LocalDate periodStart,
        LocalDate periodEnd,
        Money grossAmount,
        Money netAmount,
        Instant occurredAt) {
}
