package com.acme.hr.attendance.web;

import com.acme.hr.attendance.domain.Timesheet;
import com.acme.hr.attendance.domain.TimesheetStatus;
import com.acme.hr.attendance.internal.TimesheetService;
import com.acme.hr.shared.security.CurrentEmployeeAccess;
import com.acme.hr.shared.web.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance/timesheets")
@Validated
public class TimesheetController {

    private final TimesheetService timesheetService;
    private final CurrentEmployeeAccess access;

    public TimesheetController(TimesheetService timesheetService, CurrentEmployeeAccess access) {
        this.timesheetService = timesheetService;
        this.access = access;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceViews.TimesheetView generate(
            @Valid @RequestBody AttendanceRequests.GenerateTimesheet request,
            Authentication authentication) {
        access.requireAccess(request.employeeId(), authentication);
        return AttendanceViews.TimesheetView.from(timesheetService.generate(
                request.employeeId(), request.periodStart(), request.periodEnd()));
    }

    @GetMapping
    public PageResponse<AttendanceViews.TimesheetView> list(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) TimesheetStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            Authentication authentication) {
        UUID scopedEmployeeId = employeeId;
        if (scopedEmployeeId != null) {
            access.requireAccess(scopedEmployeeId, authentication);
        } else if (!access.isPrivileged(authentication)) {
            scopedEmployeeId = access.requireCurrentEmployee(authentication);
        }
        return PageResponse.from(timesheetService.list(scopedEmployeeId, status, page, size)
                .map(AttendanceViews.TimesheetView::from));
    }

    @GetMapping("/{id}")
    public AttendanceViews.TimesheetView get(@PathVariable UUID id, Authentication authentication) {
        Timesheet timesheet = timesheetService.get(id);
        access.requireAccess(timesheet.getEmployeeId(), authentication);
        return AttendanceViews.TimesheetView.from(timesheet);
    }

    @PostMapping("/{id}/submit")
    public AttendanceViews.TimesheetView submit(@PathVariable UUID id, Authentication authentication) {
        Timesheet timesheet = timesheetService.get(id);
        access.requireAccess(timesheet.getEmployeeId(), authentication);
        return AttendanceViews.TimesheetView.from(timesheetService.submit(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR_ADMIN')")
    public AttendanceViews.TimesheetView approve(@PathVariable UUID id,
                                                 Authentication authentication) {
        return AttendanceViews.TimesheetView.from(
                timesheetService.approve(id, authentication.getName()));
    }
}
