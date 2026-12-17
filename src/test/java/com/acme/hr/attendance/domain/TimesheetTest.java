package com.acme.hr.attendance.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimesheetTest {

    private static final UUID EMPLOYEE_ID = UUID.randomUUID();
    private static final LocalDate START = LocalDate.of(2026, 3, 1);
    private static final LocalDate END = LocalDate.of(2026, 3, 31);
    private static final Instant NOW = Instant.parse("2026-04-01T00:00:00Z");

    private static Timesheet draft() {
        return Timesheet.create(EMPLOYEE_ID, START, END, 9000, 8800, 200, BigDecimal.ONE);
    }

    @Test
    void createValidatesPeriod() {
        assertThatThrownBy(() -> Timesheet.create(EMPLOYEE_ID, END, START, 0, 0, 0, BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void createStartsAsDraft() {
        Timesheet timesheet = draft();

        assertThat(timesheet.getStatus()).isEqualTo(TimesheetStatus.DRAFT);
        assertThat(timesheet.getOvertimeMinutes()).isEqualTo(200);
    }

    @Test
    void approveRequiresSubmission() {
        Timesheet timesheet = draft();

        assertThatThrownBy(() -> timesheet.approve("manager", NOW))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void submitThenApprove() {
        Timesheet timesheet = draft();
        timesheet.submit(NOW);
        timesheet.approve("manager", NOW.plusSeconds(60));

        assertThat(timesheet.getStatus()).isEqualTo(TimesheetStatus.APPROVED);
        assertThat(timesheet.getApprovedBy()).isEqualTo("manager");
    }

    @Test
    void submitTwiceFails() {
        Timesheet timesheet = draft();
        timesheet.submit(NOW);

        assertThatThrownBy(() -> timesheet.submit(NOW))
                .isInstanceOf(IllegalStateException.class);
    }
}
