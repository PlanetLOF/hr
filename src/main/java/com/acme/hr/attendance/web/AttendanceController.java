package com.acme.hr.attendance.web;

import com.acme.hr.attendance.domain.ClockEvent;
import com.acme.hr.attendance.internal.AbsenceService;
import com.acme.hr.attendance.internal.ClockEventService;
import com.acme.hr.attendance.internal.HolidayService;
import com.acme.hr.attendance.internal.WorkScheduleService;
import com.acme.hr.shared.security.CurrentEmployeeAccess;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@Validated
public class AttendanceController {

    private final HolidayService holidayService;
    private final ClockEventService clockEventService;
    private final WorkScheduleService workScheduleService;
    private final AbsenceService absenceService;
    private final CurrentEmployeeAccess access;

    public AttendanceController(HolidayService holidayService, ClockEventService clockEventService,
                                WorkScheduleService workScheduleService, AbsenceService absenceService,
                                CurrentEmployeeAccess access) {
        this.holidayService = holidayService;
        this.clockEventService = clockEventService;
        this.workScheduleService = workScheduleService;
        this.absenceService = absenceService;
        this.access = access;
    }

    @PostMapping("/holidays")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('HR_ADMIN')")
    public AttendanceViews.HolidayView createHoliday(
            @Valid @RequestBody AttendanceRequests.CreateHoliday request) {
        return AttendanceViews.HolidayView.from(holidayService.create(
                request.holidayDate(), request.name(), request.locationId()));
    }

    @GetMapping("/holidays")
    public List<AttendanceViews.HolidayView> holidays(@RequestParam int year) {
        return holidayService.inYear(year).stream().map(AttendanceViews.HolidayView::from).toList();
    }

    @PostMapping("/clock-events")
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceViews.ClockEventView clock(
            @Valid @RequestBody AttendanceRequests.RecordClockEvent request,
            Authentication authentication) {
        access.requireAccess(request.employeeId(), authentication);
        return AttendanceViews.ClockEventView.from(clockEventService.record(
                request.employeeId(), request.eventType(), request.occurredAt(), request.note()));
    }

    @GetMapping("/clock-events")
    public List<AttendanceViews.ClockEventView> clockEvents(
            @RequestParam UUID employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Authentication authentication) {
        access.requireAccess(employeeId, authentication);
        return clockEventService.list(employeeId, from, to).stream()
                .map(AttendanceViews.ClockEventView::from).toList();
    }

    @PutMapping("/schedules")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public AttendanceViews.WorkScheduleView setSchedule(
            @Valid @RequestBody AttendanceRequests.SetSchedule request) {
        return AttendanceViews.WorkScheduleView.from(workScheduleService.set(
                request.employeeId(), request.dailyMinutes(), request.effectiveFrom()));
    }

    @GetMapping("/schedules/{employeeId}")
    public List<AttendanceViews.WorkScheduleView> schedules(@PathVariable UUID employeeId,
                                                            Authentication authentication) {
        access.requireAccess(employeeId, authentication);
        return workScheduleService.history(employeeId).stream()
                .map(AttendanceViews.WorkScheduleView::from).toList();
    }

    @GetMapping("/absences")
    public List<AttendanceViews.AbsenceView> absences(@RequestParam UUID employeeId,
                                                      Authentication authentication) {
        access.requireAccess(employeeId, authentication);
        return absenceService.forEmployee(employeeId).stream()
                .map(AttendanceViews.AbsenceView::from).toList();
    }

    /** Who is in the office today: latest clock event per employee. */
    @GetMapping("/today")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR_ADMIN')")
    public List<AttendanceViews.TodayView> today() {
        Map<UUID, ClockEvent> lastByEmployee = new LinkedHashMap<>();
        clockEventService.today().forEach(event -> lastByEmployee.put(event.getEmployeeId(), event));
        return lastByEmployee.values().stream()
                .map(event -> new AttendanceViews.TodayView(event.getEmployeeId(),
                        event.getEventType(), event.getOccurredAt()))
                .toList();
    }
}
