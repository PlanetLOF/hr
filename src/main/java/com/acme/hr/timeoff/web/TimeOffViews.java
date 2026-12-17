package com.acme.hr.timeoff.web;

import com.acme.hr.timeoff.domain.LeaveLedgerEntry;
import com.acme.hr.timeoff.domain.LeaveType;
import com.acme.hr.timeoff.domain.LedgerEntryType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * HTTP response payloads for the Time Off module.
 */
public final class TimeOffViews {

    private TimeOffViews() {
    }

    public record LeaveTypeView(UUID id, String code, String name, boolean paid,
                                BigDecimal annualEntitlementDays, boolean active) {

        public static LeaveTypeView from(LeaveType leaveType) {
            return new LeaveTypeView(leaveType.getId(), leaveType.getCode(), leaveType.getName(),
                    leaveType.isPaid(), leaveType.getAnnualEntitlementDays(), leaveType.isActive());
        }
    }

    public record LedgerEntryView(UUID id, UUID employeeId, UUID leaveTypeId,
                                  LedgerEntryType entryType, BigDecimal days,
                                  LocalDate effectiveDate, String note, Instant createdAt) {

        public static LedgerEntryView from(LeaveLedgerEntry entry) {
            return new LedgerEntryView(entry.getId(), entry.getEmployeeId(), entry.getLeaveTypeId(),
                    entry.getEntryType(), entry.getDays(), entry.getEffectiveDate(),
                    entry.getNote(), entry.getCreatedAt());
        }
    }
}
