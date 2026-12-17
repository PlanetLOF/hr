package com.acme.hr.employees.internal;

import com.acme.hr.employees.api.ContractType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Input models for the Employees application service.
 */
public final class EmployeeCommands {

    private EmployeeCommands() {
    }

    public record Hire(
            String employeeNumber,
            String firstName,
            String lastName,
            String email,
            LocalDate hireDate,
            UUID orgUnitId,
            UUID positionId,
            UUID managerId) {
    }

    public record UpdatePersonalData(String firstName, String lastName, String email) {
    }

    public record AddContract(ContractType type, LocalDate startDate, LocalDate endDate, BigDecimal weeklyHours) {
    }

    public record Assign(UUID orgUnitId, UUID positionId, UUID managerId, LocalDate validFrom) {
    }

    public record Terminate(LocalDate terminationDate) {
    }
}
