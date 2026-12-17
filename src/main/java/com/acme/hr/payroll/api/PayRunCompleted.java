package com.acme.hr.payroll.api;

import com.acme.hr.shared.money.Money;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Published when a pay run is approved. Accounting and notifications
 * consume this.
 */
public record PayRunCompleted(
        UUID payRunId,
        LocalDate periodStart,
        LocalDate periodEnd,
        int payslipCount,
        Money totalNet,
        Instant occurredAt) {
}
