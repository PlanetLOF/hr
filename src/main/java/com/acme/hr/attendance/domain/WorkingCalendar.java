package com.acme.hr.attendance.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

/**
 * Working-day calculation excluding weekends and a set of holidays.
 */
public final class WorkingCalendar {

    private WorkingCalendar() {
    }

    public static int workingDays(LocalDate start, LocalDate end, Set<LocalDate> holidays) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("end must not be before start");
        }
        int workingDays = 0;
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            DayOfWeek dayOfWeek = date.getDayOfWeek();
            boolean weekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
            if (!weekend && !holidays.contains(date)) {
                workingDays++;
            }
        }
        return workingDays;
    }
}
