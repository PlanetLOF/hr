package com.acme.hr.employees.web;

import com.acme.hr.employees.api.ContractType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * HTTP request payloads for the Employees module.
 */
public final class EmployeeRequests {

    private EmployeeRequests() {
    }

    public record Hire(
            @NotBlank @Size(max = 32) String employeeNumber,
            @NotBlank @Size(max = 100) String firstName,
            @NotBlank @Size(max = 100) String lastName,
            @NotBlank @Email @Size(max = 255) String email,
            @NotNull LocalDate hireDate,
            @NotNull UUID orgUnitId,
            @NotNull UUID positionId,
            UUID managerId) {
    }

    public record UpdatePersonalData(
            @NotBlank @Size(max = 100) String firstName,
            @NotBlank @Size(max = 100) String lastName,
            @NotBlank @Email @Size(max = 255) String email) {
    }

    public record AddContract(
            @NotNull ContractType type,
            @NotNull LocalDate startDate,
            LocalDate endDate,
            @NotNull @DecimalMin("0.01") BigDecimal weeklyHours) {
    }

    public record Assign(
            @NotNull UUID orgUnitId,
            @NotNull UUID positionId,
            UUID managerId,
            @NotNull LocalDate validFrom) {
    }

    public record Terminate(@NotNull LocalDate terminationDate) {
    }
}
