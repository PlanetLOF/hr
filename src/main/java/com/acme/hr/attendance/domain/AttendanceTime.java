package com.acme.hr.attendance.domain;

import java.time.ZoneId;

/**
 * Attendance-wide settings. The work location (and therefore its time
 * zone) is not yet part of the employee assignment, so the company
 * operates on the Myanmar time zone.
 */
public final class AttendanceTime {

    public static final ZoneId ZONE = ZoneId.of("Asia/Yangon");

    private AttendanceTime() {
    }
}
