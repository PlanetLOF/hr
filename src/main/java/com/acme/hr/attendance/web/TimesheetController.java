package com.acme.hr.attendance.web;

import com.acme.hr.attendance.domain.TimesheetStatus;
import com.acme.hr.attendance.internal.TimesheetService;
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

    public TimesheetController(TimesheetService timesheetService) {
        this.timesheetService = timesheetService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceViews.TimesheetView generate(
            @Valid @RequestBody AttendanceRequests.GenerateTimesheet request) {
        return AttendanceViews.TimesheetView.from(timesheetService.generate(
                request.employeeId(), request.periodStart(), request.periodEnd()));
    }

    @GetMapping
    public PageResponse<AttendanceViews.TimesheetView> list(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) TimesheetStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(timesheetService.list(employeeId, status, page, size)
                .map(AttendanceViews.TimesheetView::from));
    }

    @GetMapping("/{id}")
    public AttendanceViews.TimesheetView get(@PathVariable UUID id) {
        return AttendanceViews.TimesheetView.from(timesheetService.get(id));
    }

    @PostMapping("/{id}/submit")
    public AttendanceViews.TimesheetView submit(@PathVariable UUID id) {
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
