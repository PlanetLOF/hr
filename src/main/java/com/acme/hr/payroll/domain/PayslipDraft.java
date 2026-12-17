package com.acme.hr.payroll.domain;

import com.acme.hr.shared.money.Money;

import java.util.List;

/**
 * Result of a payroll calculation for one employee.
 */
public record PayslipDraft(
        List<LineDraft> lines,
        Money gross,
        Money deductions,
        Money net,
        Money employerSocialSecurity) {

    public PayslipDraft {
        lines = List.copyOf(lines);
    }

    public record LineDraft(PayrollComponent component, String description, Money amount) {
    }
}
