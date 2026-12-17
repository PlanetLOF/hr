package com.acme.hr.timeoff.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LeaveLedgerEntryTest {

    private static final UUID EMPLOYEE_ID = UUID.randomUUID();
    private static final UUID LEAVE_TYPE_ID = UUID.randomUUID();
    private static final LocalDate TODAY = LocalDate.of(2026, 3, 1);

    @Test
    void rejectsZeroDays() {
        assertThatThrownBy(() -> new LeaveLedgerEntry(EMPLOYEE_ID, LEAVE_TYPE_ID,
                LedgerEntryType.ADJUSTMENT, BigDecimal.ZERO, TODAY, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNegativeAccrual() {
        assertThatThrownBy(() -> new LeaveLedgerEntry(EMPLOYEE_ID, LEAVE_TYPE_ID,
                LedgerEntryType.ACCRUAL, BigDecimal.ONE.negate(), TODAY, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsPositiveUsage() {
        assertThatThrownBy(() -> new LeaveLedgerEntry(EMPLOYEE_ID, LEAVE_TYPE_ID,
                LedgerEntryType.USAGE, BigDecimal.ONE, TODAY, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
