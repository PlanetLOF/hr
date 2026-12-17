package com.acme.hr.timeoff.api;

/**
 * Lifecycle of a time-off request.
 *
 * <pre>
 * SUBMITTED ──approve──▶ APPROVED ──cancel──▶ CANCELLED
 *     │                                          ▲
 *     ├──reject──▶ REJECTED                      │
 *     └──cancel──────────────────────────────────┘
 * </pre>
 */
public enum TimeOffRequestStatus {
    SUBMITTED,
    APPROVED,
    REJECTED,
    CANCELLED
}
