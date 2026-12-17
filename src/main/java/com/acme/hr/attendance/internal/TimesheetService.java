package com.acme.hr.attendance.internal;

import com.acme.hr.attendance.api.TimesheetApproved;
import com.acme.hr.attendance.domain.AttendanceTime;
import com.acme.hr.attendance.domain.ClockEvent;
import com.acme.hr.attendance.domain.ClockEventPairing;
import com.acme.hr.attendance.domain.Timesheet;
import com.acme.hr.attendance.domain.TimesheetStatus;
import com.acme.hr.attendance.domain.WorkingCalendar;
import com.acme.hr.attendance.persistence.ClockEventRepository;
import com.acme.hr.attendance.persistence.TimesheetRepository;
import com.acme.hr.employees.api.EmployeeApi;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import com.acme.hr.shared.id.EmployeeId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Builds timesheets from clock events, work schedules, holidays and
 * absences, and publishes approved totals for Payroll.
 */
@Service
@Transactional
public class TimesheetService {

    private final TimesheetRepository timesheets;
    private final ClockEventRepository clockEvents;
    private final AbsenceService absences;
    private final WorkScheduleService schedules;
    private final HolidayService holidays;
    private final EmployeeApi employees;
    private final ApplicationEventPublisher events;

    public TimesheetService(TimesheetRepository timesheets, ClockEventRepository clockEvents,
                            AbsenceService absences, WorkScheduleService schedules,
                            HolidayService holidays, EmployeeApi employees,
                            ApplicationEventPublisher events) {
        this.timesheets = timesheets;
        this.clockEvents = clockEvents;
        this.absences = absences;
        this.schedules = schedules;
        this.holidays = holidays;
        this.employees = employees;
        this.events = events;
    }

    public Timesheet generate(UUID employeeId, LocalDate periodStart, LocalDate periodEnd) {
        if (periodEnd.isBefore(periodStart)) {
            throw new IllegalArgumentException("periodEnd must not be before periodStart");
        }
        employees.findById(EmployeeId.of(employeeId))
                .orElseThrow(() -> NotFoundException.of("Employee", employeeId));
        if (timesheets.existsByEmployeeIdAndPeriodStartAndPeriodEnd(employeeId, periodStart, periodEnd)) {
            throw new BusinessRuleException("A timesheet already exists for this period");
        }

        Instant from = periodStart.atStartOfDay(AttendanceTime.ZONE).toInstant();
        Instant to = periodEnd.plusDays(1).atStartOfDay(AttendanceTime.ZONE).toInstant();
        List<ClockEvent> clockEvents =
                this.clockEvents.findByEmployeeIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAt(
                        employeeId, from, to);
        int workedMinutes = ClockEventPairing.workedMinutes(clockEvents);

        Set<LocalDate> holidayDates = holidays.datesBetween(periodStart, periodEnd);
        int workingDays = WorkingCalendar.workingDays(periodStart, periodEnd, holidayDates);
        int scheduledMinutes = workingDays * schedules.dailyMinutes(employeeId, periodStart);
        int overtimeMinutes = Math.max(0, workedMinutes - scheduledMinutes);
        BigDecimal absenceDays = absences.overlapDays(employeeId, periodStart, periodEnd);

        return timesheets.save(Timesheet.create(employeeId, periodStart, periodEnd,
                workedMinutes, scheduledMinutes, overtimeMinutes, absenceDays));
    }

    public Timesheet submit(UUID timesheetId) {
        Timesheet timesheet = require(timesheetId);
        timesheet.submit(Instant.now());
        return timesheet;
    }

    public Timesheet approve(UUID timesheetId, String approver) {
        Timesheet timesheet = require(timesheetId);
        timesheet.approve(approver, Instant.now());

        events.publishEvent(new TimesheetApproved(EmployeeId.of(timesheet.getEmployeeId()),
                timesheet.getId(), timesheet.getPeriodStart(), timesheet.getPeriodEnd(),
                timesheet.getWorkedMinutes(), timesheet.getOvertimeMinutes(),
                timesheet.getAbsenceDays(), Instant.now()));
        return timesheet;
    }

    @Transactional(readOnly = true)
    public Timesheet get(UUID timesheetId) {
        return require(timesheetId);
    }

    @Transactional(readOnly = true)
    public Page<Timesheet> list(UUID employeeId, TimesheetStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "periodStart"));
        if (employeeId != null && status != null) {
            return timesheets.findByEmployeeIdAndStatus(employeeId, status, pageable);
        }
        if (employeeId != null) {
            return timesheets.findByEmployeeId(employeeId, pageable);
        }
        if (status != null) {
            return timesheets.findByStatus(status, pageable);
        }
        return timesheets.findAll(pageable);
    }

    private Timesheet require(UUID timesheetId) {
        return timesheets.findById(timesheetId)
                .orElseThrow(() -> NotFoundException.of("Timesheet", timesheetId));
    }
}
