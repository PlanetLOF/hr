package com.acme.hr.timeoff.web;

import com.acme.hr.timeoff.internal.LeaveTypeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/time-off/leave-types")
public class LeaveTypeController {

    private final LeaveTypeService leaveTypeService;

    public LeaveTypeController(LeaveTypeService leaveTypeService) {
        this.leaveTypeService = leaveTypeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('HR_ADMIN')")
    public TimeOffViews.LeaveTypeView create(@Valid @RequestBody TimeOffRequests.CreateLeaveType request) {
        return TimeOffViews.LeaveTypeView.from(leaveTypeService.create(
                request.code(), request.name(), request.paid(), request.annualEntitlementDays()));
    }

    @GetMapping
    public List<TimeOffViews.LeaveTypeView> list() {
        return leaveTypeService.all().stream().map(TimeOffViews.LeaveTypeView::from).toList();
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public TimeOffViews.LeaveTypeView deactivate(@PathVariable UUID id) {
        return TimeOffViews.LeaveTypeView.from(leaveTypeService.deactivate(id));
    }
}
