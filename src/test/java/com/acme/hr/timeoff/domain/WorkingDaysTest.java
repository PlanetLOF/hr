package com.acme.hr.timeoff.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WorkingDaysTest {

    @Test
    void countsWeekdaysOnly() {
        // Monday 2026-03-02 .. Sunday 2026-03-08
        BigDecimal days = WorkingDays.between(
                LocalDate.of(2026, 3, 2), LocalDate.of(2026, 3, 8));

        assertThat(days).isEqualByComparingTo("5");
    }

    @Test
    void countsSingleWeekday() {
        BigDecimal days = WorkingDays.between(
                LocalDate.of(2026, 3, 3), LocalDate.of(2026, 3, 3));

        assertThat(days).isEqualByComparingTo("1");
    }

    @Test
    void rejectsPeriodWithoutWorkingDays() {
        // Saturday .. Sunday
        assertThatThrownBy(() -> WorkingDays.between(
                LocalDate.of(2026, 3, 7), LocalDate.of(2026, 3, 8)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no working days");
    }

    @Test
    void rejectsEndBeforeStart() {
        assertThatThrownBy(() -> WorkingDays.between(
                LocalDate.of(2026, 3, 9), LocalDate.of(2026, 3, 2)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
