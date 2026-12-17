package com.acme.hr.payroll.domain;

import com.acme.hr.shared.money.Money;

import java.math.BigDecimal;
import java.util.List;

/**
 * Everything a jurisdiction calculator needs for one employee and pay
 * period. Statutory tables are effective-dated configuration resolved
 * by the caller.
 */
public record PayrollCalculationInput(
        Money baseSalary,
        int overtimeMinutes,
        BigDecimal unpaidLeaveDays,
        int workingDaysInPeriod,
        BigDecimal overtimeMultiplier,
        List<TaxBracket> taxBrackets,
        SocialSecurityRate socialSecurityRate) {

    public PayrollCalculationInput {
        taxBrackets = List.copyOf(taxBrackets);
    }
}
