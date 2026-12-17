package com.acme.hr.timeoff.domain;

/**
 * Kind of balance movement. Sign conventions are enforced when an
 * entry is created: accruals are positive, usage and expiry negative,
 * adjustments may be either.
 */
public enum LedgerEntryType {
    ACCRUAL,
    USAGE,
    ADJUSTMENT,
    CARRYOVER,
    EXPIRY
}
