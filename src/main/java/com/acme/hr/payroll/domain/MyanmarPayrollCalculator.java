package com.acme.hr.payroll.domain;

import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.money.Money;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Payroll for Myanmar (MMK, Yangon). Statutory assumptions:
 *
 * <ul>
 *   <li>Daily rate = monthly base / working days in the pay period.</li>
 *   <li>Overtime = (daily rate / 480 minutes) × overtime minutes × multiplier.</li>
 *   <li>Social security = min(base salary, wage ceiling) × configured rate,
 *       employee share deducted, employer share reported separately.</li>
 *   <li>Taxable income = gross − unpaid leave − employee social security.</li>
 *   <li>PIT = progressive annual schedule applied to taxable × 12, divided by 12.</li>
 * </ul>
 *
 * Brackets and contribution rates are configuration (annual Union Tax Law),
 * never hardcoded.
 */
@Component
public class MyanmarPayrollCalculator implements PayrollCalculator {

    private static final String CURRENCY = "MMK";
    private static final BigDecimal MINUTES_PER_WORKING_DAY = BigDecimal.valueOf(480);
    private static final int RATE_SCALE = 6;

    @Override
    public PayslipDraft calculate(PayrollCalculationInput input) {
        if (input.workingDaysInPeriod() <= 0) {
            throw new BusinessRuleException("The pay period contains no working days");
        }
        Money base = input.baseSalary();

        BigDecimal dailyRate = base.amount()
                .divide(BigDecimal.valueOf(input.workingDaysInPeriod()), 4, RoundingMode.HALF_UP);

        Money overtime = Money.mmk(dailyRate
                .divide(MINUTES_PER_WORKING_DAY, RATE_SCALE, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(input.overtimeMinutes()))
                .multiply(input.overtimeMultiplier())
                .setScale(2, RoundingMode.HALF_UP).toPlainString());

        Money unpaidLeave = Money.mmk(dailyRate.multiply(input.unpaidLeaveDays())
                .setScale(2, RoundingMode.HALF_UP).toPlainString());

        Money employeeSocialSecurity = Money.mmk("0");
        Money employerSocialSecurity = Money.mmk("0");
        SocialSecurityRate socialSecurity = input.socialSecurityRate();
        if (socialSecurity != null) {
            BigDecimal contributionBase = base.amount().min(socialSecurity.getWageCeiling());
            employeeSocialSecurity = Money.mmk(contributionBase
                    .multiply(socialSecurity.getEmployeeRate())
                    .setScale(2, RoundingMode.HALF_UP).toPlainString());
            employerSocialSecurity = Money.mmk(contributionBase
                    .multiply(socialSecurity.getEmployerRate())
                    .setScale(2, RoundingMode.HALF_UP).toPlainString());
        }

        Money gross = base.plus(overtime);
        Money taxable = gross.minus(unpaidLeave).minus(employeeSocialSecurity);
        Money pit = monthlyIncomeTax(taxable, input.taxBrackets());

        List<PayslipDraft.LineDraft> lines = new ArrayList<>();
        lines.add(new PayslipDraft.LineDraft(PayrollComponent.BASE_SALARY, "Base salary", base));
        if (overtime.amount().signum() > 0) {
            lines.add(new PayslipDraft.LineDraft(PayrollComponent.OVERTIME,
                    "Overtime (%d min × %s)".formatted(input.overtimeMinutes(),
                            input.overtimeMultiplier().toPlainString()), overtime));
        }
        if (unpaidLeave.amount().signum() > 0) {
            lines.add(new PayslipDraft.LineDraft(PayrollComponent.UNPAID_LEAVE,
                    "Unpaid leave (%s day(s))".formatted(input.unpaidLeaveDays().toPlainString()),
                    Money.mmk(unpaidLeave.amount().negate().toPlainString())));
        }
        if (employeeSocialSecurity.amount().signum() > 0) {
            lines.add(new PayslipDraft.LineDraft(PayrollComponent.SOCIAL_SECURITY,
                    "Social security (employee)",
                    Money.mmk(employeeSocialSecurity.amount().negate().toPlainString())));
        }
        if (pit.amount().signum() > 0) {
            lines.add(new PayslipDraft.LineDraft(PayrollComponent.INCOME_TAX, "Income tax (PIT)",
                    Money.mmk(pit.amount().negate().toPlainString())));
        }

        Money deductions = unpaidLeave.plus(employeeSocialSecurity).plus(pit);
        Money net = gross.minus(deductions);
        return new PayslipDraft(lines, gross, deductions, net, employerSocialSecurity);
    }

    private Money monthlyIncomeTax(Money taxable, List<TaxBracket> brackets) {
        if (brackets.isEmpty()) {
            throw new BusinessRuleException(
                    "No income tax brackets are configured for this period");
        }
        BigDecimal annualTaxable = taxable.amount().multiply(BigDecimal.valueOf(12));
        if (annualTaxable.signum() <= 0) {
            return Money.mmk("0");
        }
        BigDecimal annualTax = BigDecimal.ZERO;
        for (TaxBracket bracket : brackets) {
            if (annualTaxable.compareTo(bracket.getLowerBound()) <= 0) {
                continue;
            }
            BigDecimal upper = bracket.getUpperBound() == null
                    ? annualTaxable
                    : annualTaxable.min(bracket.getUpperBound());
            BigDecimal band = upper.subtract(bracket.getLowerBound());
            if (band.signum() > 0) {
                annualTax = annualTax.add(band.multiply(bracket.getRate()));
            }
        }
        return Money.mmk(annualTax.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP)
                .toPlainString());
    }
}
