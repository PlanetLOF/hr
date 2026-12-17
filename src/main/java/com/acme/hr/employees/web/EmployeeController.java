package com.acme.hr.employees.web;

import com.acme.hr.employees.api.EmployeeStatus;
import com.acme.hr.employees.api.EmployeeView;
import com.acme.hr.employees.internal.EmployeeCommands;
import com.acme.hr.employees.internal.EmployeeService;
import com.acme.hr.shared.web.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employees")
@Validated
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('HR_ADMIN')")
    public EmployeeView hire(@Valid @RequestBody EmployeeRequests.Hire request) {
        return employeeService.hire(new EmployeeCommands.Hire(
                request.employeeNumber(), request.firstName(), request.lastName(), request.email(),
                request.hireDate(), request.orgUnitId(), request.positionId(), request.managerId()));
    }

    @GetMapping("/{id}")
    public EmployeeView get(@PathVariable UUID id) {
        return employeeService.get(id);
    }

    @GetMapping
    public PageResponse<EmployeeView> list(
            @RequestParam(required = false) EmployeeStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(employeeService.list(status, page, size));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public EmployeeView updatePersonalData(@PathVariable UUID id,
                                           @Valid @RequestBody EmployeeRequests.UpdatePersonalData request) {
        return employeeService.updatePersonalData(id,
                new EmployeeCommands.UpdatePersonalData(request.firstName(), request.lastName(), request.email()));
    }

    @PostMapping("/{id}/contracts")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public EmployeeView addContract(@PathVariable UUID id,
                                    @Valid @RequestBody EmployeeRequests.AddContract request) {
        return employeeService.addContract(id, new EmployeeCommands.AddContract(
                request.type(), request.startDate(), request.endDate(), request.weeklyHours()));
    }

    @PostMapping("/{id}/assignments")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public EmployeeView assign(@PathVariable UUID id,
                               @Valid @RequestBody EmployeeRequests.Assign request) {
        return employeeService.assign(id, new EmployeeCommands.Assign(
                request.orgUnitId(), request.positionId(), request.managerId(), request.validFrom()));
    }

    @PostMapping("/{id}/terminate")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public EmployeeView terminate(@PathVariable UUID id,
                                  @Valid @RequestBody EmployeeRequests.Terminate request) {
        return employeeService.terminate(id, new EmployeeCommands.Terminate(request.terminationDate()));
    }
}
