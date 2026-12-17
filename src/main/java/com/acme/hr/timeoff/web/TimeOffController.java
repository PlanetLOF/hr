package com.acme.hr.timeoff.web;

import com.acme.hr.shared.id.EmployeeId;
import com.acme.hr.shared.web.PageResponse;
import com.acme.hr.timeoff.api.BalanceView;
import com.acme.hr.timeoff.api.TimeOffRequestStatus;
import com.acme.hr.timeoff.api.TimeOffRequestView;
import com.acme.hr.timeoff.internal.TimeOffService;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/time-off")
@Validated
public class TimeOffController {

    private final TimeOffService timeOffService;

    public TimeOffController(TimeOffService timeOffService) {
        this.timeOffService = timeOffService;
    }

    @PostMapping("/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public TimeOffRequestView submit(@Valid @RequestBody TimeOffRequests.Submit request) {
        return timeOffService.submit(request.employeeId(), request.leaveTypeId(),
                request.startDate(), request.endDate(), request.reason());
    }

    @GetMapping("/requests")
    public PageResponse<TimeOffRequestView> list(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) TimeOffRequestStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(timeOffService.requests(employeeId, status, page, size));
    }

    @GetMapping("/requests/{id}")
    public TimeOffRequestView get(@PathVariable UUID id) {
        return timeOffService.get(id);
    }

    @PostMapping("/requests/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR_ADMIN')")
    public TimeOffRequestView approve(@PathVariable UUID id, Authentication authentication) {
        return timeOffService.approve(id, authentication.getName());
    }

    @PostMapping("/requests/{id}/reject")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR_ADMIN')")
    public TimeOffRequestView reject(@PathVariable UUID id, Authentication authentication) {
        return timeOffService.reject(id, authentication.getName());
    }

    @PostMapping("/requests/{id}/cancel")
    public TimeOffRequestView cancel(@PathVariable UUID id, Authentication authentication) {
        return timeOffService.cancel(id, authentication.getName());
    }

    @GetMapping("/employees/{employeeId}/balances")
    public List<BalanceView> balances(@PathVariable UUID employeeId) {
        return timeOffService.balances(EmployeeId.of(employeeId));
    }

    @PostMapping("/ledger/adjustments")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public TimeOffViews.LedgerEntryView adjust(@Valid @RequestBody TimeOffRequests.Adjust request) {
        return TimeOffViews.LedgerEntryView.from(timeOffService.adjust(request.employeeId(),
                request.leaveTypeId(), request.days(), request.effectiveDate(), request.note()));
    }
}
