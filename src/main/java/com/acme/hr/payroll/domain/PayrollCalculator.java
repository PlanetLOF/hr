package com.acme.hr.payroll.domain;

/**
 * Jurisdiction-specific payroll calculation. Myanmar is implemented by
 * {@link MyanmarPayrollCalculator}; other countries plug in their own
 * implementation without touching the pay run workflow.
 */
public interface PayrollCalculator {

    PayslipDraft calculate(PayrollCalculationInput input);
}
