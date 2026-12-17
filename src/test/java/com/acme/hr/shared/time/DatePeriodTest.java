package com.acme.hr.shared.time;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DatePeriodTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);

    @Test
    void rejectsEndBeforeStart() {
        assertThatThrownBy(() -> new DatePeriod(START, START.minusDays(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void containsDatesWithinInclusiveRange() {
        DatePeriod period = new DatePeriod(START, START.plusDays(10));

        assertThat(period.contains(START)).isTrue();
        assertThat(period.contains(START.plusDays(10))).isTrue();
        assertThat(period.contains(START.plusDays(11))).isFalse();
    }

    @Test
    void openEndedPeriodContainsFutureDates() {
        DatePeriod period = DatePeriod.from(START);

        assertThat(period.isOpenEnded()).isTrue();
        assertThat(period.contains(START.plusYears(10))).isTrue();
    }

    @Test
    void detectsOverlap() {
        DatePeriod first = new DatePeriod(START, START.plusDays(10));
        DatePeriod second = new DatePeriod(START.plusDays(5), START.plusDays(15));
        DatePeriod disjoint = new DatePeriod(START.plusDays(20), START.plusDays(30));

        assertThat(first.overlaps(second)).isTrue();
        assertThat(first.overlaps(disjoint)).isFalse();
    }
}
