package com.acme.hr.payroll.domain;

import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.money.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MyanmarPayrollCalculatorTest {

    private final MyanmarPayrollCalculator calculator = new MyanmarPayrollCalculator();

    private static TaxBracket bracket(String lower, String upper, String rate) {
        return new TaxBracket(LocalDate.of(2026, 1, 1),
                new BigDecimal(lower),
                upper == null ? null : new BigDecimal(upper),
                new BigDecimal(rate));
    }

    private static final List<TaxBracket> BRACKETS = List.of(
            bracket("0", "4000000", "0"),
            bracket("4000000", "8000000", "0.05"),
            bracket("8000000", null, "0.10"));

    private static SocialSecurityRate socialSecurity() {
        return new SocialSecurityRate(LocalDate.of(2026, 1, 1),
                new BigDecimal("0.02"), new BigDecimal("0.03"), new BigDecimal("300000"));
    }

    @Test
    void computesSocialSecurityAndProgressivePit() {
        PayrollCalculationInput input = new PayrollCalculationInput(
                Money.mmk("1000000"), 0, BigDecimal.ZERO, 20, new BigDecimal("2"),
                BRACKETS, socialSecurity());

        PayslipDraft draft = calculator.calculate(input);

        // SS employee: 300,000 x 2% = 6,000. Annual taxable: (1,000,000 - 6,000) x 12 = 11,928,000.
        // Tax: 4M x 0% + 4M x 5% + 3,928,000 x 10% = 592,800 per year = 49,400 per month.
        assertThat(draft.gross()).isEqualTo(Money.mmk("1000000"));
        assertThat(draft.deductions()).isEqualTo(Money.mmk("55400"));
        assertThat(draft.net()).isEqualTo(Money.mmk("944600"));
        assertThat(draft.employerSocialSecurity()).isEqualTo(Money.mmk("9000"));
        assertThat(draft.lines()).extracting(PayslipDraft.LineDraft::component)
                .containsExactly(PayrollComponent.BASE_SALARY,
                        PayrollComponent.SOCIAL_SECURITY, PayrollComponent.INCOME_TAX);
    }

    @Test
    void paysOvertimeAndDeductsUnpaidLeave() {
        PayrollCalculationInput input = new PayrollCalculationInput(
                Money.mmk("1000000"), 600, BigDecimal.valueOf(2), 20, new BigDecimal("2"),
                List.of(bracket("0", null, "0")), null);

        PayslipDraft draft = calculator.calculate(input);

        // Daily 50,000; per minute 104.166667; 600 min x 2 = 125,000.
        // Unpaid leave: 2 x 50,000 = 100,000.
        assertThat(draft.gross()).isEqualTo(Money.mmk("1125000"));
        assertThat(draft.net()).isEqualTo(Money.mmk("1025000"));
        assertThat(draft.lines()).extracting(PayslipDraft.LineDraft::component)
                .containsExactly(PayrollComponent.BASE_SALARY, PayrollComponent.OVERTIME,
                        PayrollComponent.UNPAID_LEAVE);
    }

    @Test
    void failsWithoutTaxBrackets() {
        PayrollCalculationInput input = new PayrollCalculationInput(
                Money.mmk("1000000"), 0, BigDecimal.ZERO, 20, new BigDecimal("2"),
                List.of(), null);

        assertThatThrownBy(() -> calculator.calculate(input))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("tax brackets");
    }

    @Test
    void failsWithoutWorkingDays() {
        PayrollCalculationInput input = new PayrollCalculationInput(
                Money.mmk("1000000"), 0, BigDecimal.ZERO, 0, new BigDecimal("2"),
                BRACKETS, null);

        assertThatThrownBy(() -> calculator.calculate(input))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("working days");
    }

    @Test
    void noTaxForIncomeBelowFirstTaxableBand() {
        PayrollCalculationInput input = new PayrollCalculationInput(
                Money.mmk("300000"), 0, BigDecimal.ZERO, 20, new BigDecimal("2"),
                BRACKETS, null);

        PayslipDraft draft = calculator.calculate(input);

        assertThat(draft.net()).isEqualTo(Money.mmk("300000"));
        assertThat(draft.lines()).extracting(PayslipDraft.LineDraft::component)
                .containsExactly(PayrollComponent.BASE_SALARY);
    }
}
