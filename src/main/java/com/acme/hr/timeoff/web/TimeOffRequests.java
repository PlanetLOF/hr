package com.acme.hr.timeoff.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * HTTP request payloads for the Time Off module.
 */
public final class TimeOffRequests {

    private TimeOffRequests() {
    }

    public record CreateLeaveType(
            @NotBlank @Size(max = 32) String code,
            @NotBlank @Size(max = 255) String name,
            boolean paid,
            @NotNull @DecimalMin("0") BigDecimal annualEntitlementDays) {
    }

    public record Submit(
            @NotNull UUID employeeId,
            @NotNull UUID leaveTypeId,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @Size(max = 500) String reason) {
    }

    public record Adjust(
            @NotNull UUID employeeId,
            @NotNull UUID leaveTypeId,
            @NotNull BigDecimal days,
            @NotNull LocalDate effectiveDate,
            @Size(max = 500) String note) {
    }
}
