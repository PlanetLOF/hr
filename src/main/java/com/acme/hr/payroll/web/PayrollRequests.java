package com.acme.hr.payroll.web;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * HTTP request payloads for the Payroll module.
 */
public final class PayrollRequests {

    private PayrollRequests() {
    }

    public record SetCompensation(
            @NotNull UUID employeeId,
            @NotNull @DecimalMin("0") BigDecimal baseSalary,
            @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
            @NotNull LocalDate effectiveFrom) {
    }

    public record AddTaxBracket(
            @NotNull LocalDate effectiveFrom,
            @NotNull @DecimalMin("0") BigDecimal lowerBound,
            BigDecimal upperBound,
            @NotNull @DecimalMin("0") @DecimalMax("1") BigDecimal rate) {
    }

    public record SetSocialSecurityRate(
            @NotNull LocalDate effectiveFrom,
            @NotNull @DecimalMin("0") @DecimalMax("1") BigDecimal employeeRate,
            @NotNull @DecimalMin("0") @DecimalMax("1") BigDecimal employerRate,
            @NotNull @DecimalMin("0") BigDecimal wageCeiling) {
    }

    public record OpenPayRun(
            @NotNull LocalDate periodStart,
            @NotNull LocalDate periodEnd,
            @DecimalMin("0.01") BigDecimal overtimeMultiplier) {
    }
}
