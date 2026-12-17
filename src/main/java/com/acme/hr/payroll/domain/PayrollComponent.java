package com.acme.hr.payroll.domain;

/**
 * Kinds of payslip lines. Earnings are positive, deductions negative.
 */
public enum PayrollComponent {
    BASE_SALARY,
    OVERTIME,
    ALLOWANCE,
    BONUS,
    UNPAID_LEAVE,
    SOCIAL_SECURITY,
    INCOME_TAX,
    OTHER_EARNING,
    OTHER_DEDUCTION
}
