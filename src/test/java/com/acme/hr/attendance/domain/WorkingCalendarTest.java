package com.acme.hr.attendance.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class WorkingCalendarTest {

    @Test
    void excludesWeekends() {
        // Monday .. Sunday
        int days = WorkingCalendar.workingDays(
                LocalDate.of(2026, 3, 2), LocalDate.of(2026, 3, 8), Set.of());

        assertThat(days).isEqualTo(5);
    }

    @Test
    void excludesHolidays() {
        LocalDate monday = LocalDate.of(2026, 3, 2);
        LocalDate tuesday = monday.plusDays(1);

        int days = WorkingCalendar.workingDays(monday, tuesday, Set.of(tuesday));

        assertThat(days).isEqualTo(1);
    }

    @Test
    void holidayOnWeekendDoesNotDoubleSubtract() {
        // Saturday
        LocalDate saturday = LocalDate.of(2026, 3, 7);

        int days = WorkingCalendar.workingDays(saturday, saturday.plusDays(1), Set.of(saturday));

        assertThat(days).isZero();
    }
}
