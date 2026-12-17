package com.acme.hr.employees.api;

import com.acme.hr.shared.id.EmployeeId;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Read model of an employee as exposed to other modules.
 */
public record EmployeeView(
        EmployeeId id,
        String employeeNumber,
        String firstName,
        String lastName,
        String email,
        EmployeeStatus status,
        LocalDate hireDate,
        LocalDate terminationDate,
        List<ContractView> contracts,
        List<AssignmentView> assignments) {

    public record ContractView(
            UUID id,
            ContractType type,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal weeklyHours) {
    }

    public record AssignmentView(
            UUID id,
            UUID orgUnitId,
            UUID positionId,
            UUID managerId,
            LocalDate validFrom,
            LocalDate validTo) {
    }
}
