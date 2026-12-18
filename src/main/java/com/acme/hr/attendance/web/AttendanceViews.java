package com.acme.hr.attendance.web;

import com.acme.hr.attendance.domain.Absence;
import com.acme.hr.attendance.domain.AbsenceStatus;
import com.acme.hr.attendance.domain.ClockEvent;
import com.acme.hr.attendance.domain.ClockEventType;
import com.acme.hr.attendance.domain.Holiday;
import com.acme.hr.attendance.domain.Timesheet;
import com.acme.hr.attendance.domain.TimesheetStatus;
import com.acme.hr.attendance.domain.WorkSchedule;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * HTTP response payloads for the Attendance module.
 */
public final class AttendanceViews {

    private AttendanceViews() {
    }

    public record HolidayView(UUID id, LocalDate holidayDate, String name, UUID locationId) {

        public static HolidayView from(Holiday holiday) {
            return new HolidayView(holiday.getId(), holiday.getHolidayDate(), holiday.getName(),
                    holiday.getLocationId());
        }
    }

    public record ClockEventView(UUID id, UUID employeeId, ClockEventType eventType,
                                 Instant occurredAt, String source, String note) {

        public static ClockEventView from(ClockEvent event) {
            return new ClockEventView(event.getId(), event.getEmployeeId(), event.getEventType(),
                    event.getOccurredAt(), event.getSource(), event.getNote());
        }
    }

    public record WorkScheduleView(UUID id, UUID employeeId, int dailyMinutes,
                                   LocalDate effectiveFrom, LocalDate effectiveTo) {

        public static WorkScheduleView from(WorkSchedule schedule) {
            return new WorkScheduleView(schedule.getId(), schedule.getEmployeeId(),
                    schedule.getDailyMinutes(), schedule.getEffectiveFrom(), schedule.getEffectiveTo());
        }
    }

    public record AbsenceView(UUID id, UUID requestId, UUID employeeId, UUID leaveTypeId,
                              LocalDate startDate, LocalDate endDate, BigDecimal days,
                              boolean paid, AbsenceStatus status) {

        public static AbsenceView from(Absence absence) {
            return new AbsenceView(absence.getId(), absence.getRequestId(), absence.getEmployeeId(),
                    absence.getLeaveTypeId(), absence.getStartDate(), absence.getEndDate(),
                    absence.getDays(), absence.isPaid(), absence.getStatus());
        }
    }

    /** Latest clock event of an employee today. */
    public record TodayView(UUID employeeId, ClockEventType status, Instant lastEventAt) {
    }

    public record TimesheetView(UUID id, UUID employeeId, LocalDate periodStart, LocalDate periodEnd,
                                TimesheetStatus status, int workedMinutes, int scheduledMinutes,
                                int overtimeMinutes, BigDecimal absenceDays, Instant submittedAt,
                                String approvedBy, Instant approvedAt) {

        public static TimesheetView from(Timesheet timesheet) {
            return new TimesheetView(timesheet.getId(), timesheet.getEmployeeId(),
                    timesheet.getPeriodStart(), timesheet.getPeriodEnd(), timesheet.getStatus(),
                    timesheet.getWorkedMinutes(), timesheet.getScheduledMinutes(),
                    timesheet.getOvertimeMinutes(), timesheet.getAbsenceDays(),
                    timesheet.getSubmittedAt(), timesheet.getApprovedBy(), timesheet.getApprovedAt());
        }
    }
}
