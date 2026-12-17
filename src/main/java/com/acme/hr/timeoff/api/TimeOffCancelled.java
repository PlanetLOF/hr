package com.acme.hr.timeoff.api;

import com.acme.hr.shared.id.EmployeeId;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Published when a request is cancelled. If it had been approved,
 * {@code wasApproved} is true and the consumed balance was returned.
 */
public record TimeOffCancelled(
        EmployeeId employeeId,
        UUID requestId,
        BigDecimal days,
        boolean wasApproved,
        Instant occurredAt) {
}
