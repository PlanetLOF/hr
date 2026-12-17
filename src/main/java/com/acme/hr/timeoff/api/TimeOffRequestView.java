package com.acme.hr.timeoff.api;

import com.acme.hr.shared.id.EmployeeId;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Read model of a time-off request.
 */
public record TimeOffRequestView(
        UUID id,
        EmployeeId employeeId,
        UUID leaveTypeId,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal days,
        String reason,
        TimeOffRequestStatus status,
        Instant requestedAt,
        String decidedBy,
        Instant decidedAt) {
}
