package com.acme.hr.timeoff.domain;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Working-day calculation for leave requests. Weekends are excluded;
 * public holidays are handled by the Attendance module's calendar and
 * are not subtracted yet.
 */
public final class WorkingDays {

    private WorkingDays() {
    }

    public static BigDecimal between(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("endDate must not be before startDate");
        }
        long workingDays = 0;
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            DayOfWeek dayOfWeek = date.getDayOfWeek();
            if (dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY) {
                workingDays++;
            }
        }
        if (workingDays == 0) {
            throw new IllegalArgumentException("The period contains no working days");
        }
        return BigDecimal.valueOf(workingDays);
    }
}
