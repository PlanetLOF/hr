package com.acme.hr.shared.time;

import java.time.LocalDate;
import java.util.Objects;

/**
 * An inclusive date range. {@code end == null} means the period is open-ended.
 */
public record DatePeriod(LocalDate start, LocalDate end) {

    public DatePeriod {
        Objects.requireNonNull(start, "start");
        if (end != null && end.isBefore(start)) {
            throw new IllegalArgumentException("End date %s is before start date %s".formatted(end, start));
        }
    }

    public static DatePeriod from(LocalDate start) {
        return new DatePeriod(start, null);
    }

    public boolean contains(LocalDate date) {
        Objects.requireNonNull(date, "date");
        return !date.isBefore(start) && (end == null || !date.isAfter(end));
    }

    public boolean overlaps(DatePeriod other) {
        Objects.requireNonNull(other, "other");
        boolean startsBeforeOtherEnds = other.end == null || start.isAfter(other.end) == false;
        boolean otherStartsBeforeEnds = end == null || other.start.isAfter(end) == false;
        return startsBeforeOtherEnds && otherStartsBeforeEnds;
    }

    public boolean isOpenEnded() {
        return end == null;
    }
}
