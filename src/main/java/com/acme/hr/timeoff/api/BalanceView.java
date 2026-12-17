package com.acme.hr.timeoff.api;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Current leave balance for one employee and leave type.
 *
 * @param balanceDays   sum of the ledger (accrued, used, adjusted)
 * @param pendingDays   days of submitted requests not yet decided
 * @param availableDays balance minus pending, i.e. what can still be requested
 */
public record BalanceView(
        UUID leaveTypeId,
        String leaveTypeCode,
        String leaveTypeName,
        boolean paid,
        BigDecimal balanceDays,
        BigDecimal pendingDays,
        BigDecimal availableDays) {
}
