package com.acme.hr.attendance.api;

import com.acme.hr.shared.id.EmployeeId;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Published when a timesheet is approved. Payroll consumes the totals
 * as inputs for the pay run.
 */
public record TimesheetApproved(
        EmployeeId employeeId,
        UUID timesheetId,
        LocalDate periodStart,
        LocalDate periodEnd,
        int workedMinutes,
        int overtimeMinutes,
        BigDecimal absenceDays,
        Instant occurredAt) {
}
