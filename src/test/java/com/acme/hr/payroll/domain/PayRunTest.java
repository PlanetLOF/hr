package com.acme.hr.payroll.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PayRunTest {

    private static final LocalDate START = LocalDate.of(2026, 3, 1);
    private static final LocalDate END = LocalDate.of(2026, 3, 31);

    private static PayRun draft() {
        return PayRun.open(START, END, new BigDecimal("2.00"));
    }

    @Test
    void openValidatesPeriod() {
        assertThatThrownBy(() -> PayRun.open(END, START, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void openStartsAsDraft() {
        assertThat(draft().getStatus()).isEqualTo(PayRunStatus.DRAFT);
    }

    @Test
    void approveRequiresCalculation() {
        assertThatThrownBy(() -> draft().approve("admin", java.time.Instant.now()))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void fullLifecycle() {
        PayRun run = draft();
        run.markCalculated(java.time.Instant.now());
        assertThat(run.getStatus()).isEqualTo(PayRunStatus.CALCULATED);

        run.approve("admin", java.time.Instant.now());
        assertThat(run.getStatus()).isEqualTo(PayRunStatus.APPROVED);

        run.markPaid(java.time.Instant.now());
        assertThat(run.getStatus()).isEqualTo(PayRunStatus.PAID);

        run.close(java.time.Instant.now());
        assertThat(run.getStatus()).isEqualTo(PayRunStatus.CLOSED);
    }

    @Test
    void cannotPayBeforeApproval() {
        assertThatThrownBy(() -> draft().markPaid(java.time.Instant.now()))
                .isInstanceOf(IllegalStateException.class);
    }
}
