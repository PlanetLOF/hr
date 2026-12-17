package com.acme.hr.timeoff.api;

import com.acme.hr.shared.id.EmployeeId;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Published when a request is approved and the balance is consumed.
 * Attendance records the absence; Payroll values unpaid days.
 */
public record TimeOffApproved(
        EmployeeId employeeId,
        UUID requestId,
        UUID leaveTypeId,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal days,
        boolean paid,
        Instant occurredAt) {
}
