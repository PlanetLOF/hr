package com.acme.hr.payroll.web;

import com.acme.hr.employees.api.EmployeeView;
import com.acme.hr.payroll.domain.PayrollComponent;
import com.acme.hr.payroll.domain.Payslip;
import com.acme.hr.payroll.domain.PayslipDraft;
import com.acme.hr.shared.money.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PayslipDocumentsTest {

    @Test
    void htmlRendersPeriodEmployeeAndLines() {
        UUID employeeId = UUID.randomUUID();
        Payslip payslip = Payslip.fromDraft(UUID.randomUUID(), employeeId, "MMK",
                new PayslipDraft(List.of(
                        new PayslipDraft.LineDraft(PayrollComponent.BASE_SALARY, "Base salary", Money.mmk("1000000")),
                        new PayslipDraft.LineDraft(PayrollComponent.INCOME_TAX, "Income tax", Money.mmk("200000"))),
                        Money.mmk("1000000"), Money.mmk("200000"), Money.mmk("800000"), Money.mmk("30000")),
                Instant.parse("2026-04-01T00:00:00Z"));
        EmployeeView employee = new EmployeeView(
                new com.acme.hr.shared.id.EmployeeId(employeeId),
                "E001", "Aung", "Kyaw", "aung@example.com",
                null, null, null, List.of(), List.of());

        String html = PayslipDocuments.html(payslip, LocalDate.parse("2026-03-01"),
                LocalDate.parse("2026-03-31"), employee, "Acme Myanmar Co., Ltd.");

        assertThat(html).contains("Aung Kyaw (E001)");
        assertThat(html).contains("2026-03-01");
        assertThat(html).contains("2026-03-31");
        assertThat(html).contains("BASE SALARY");
        assertThat(html).contains("INCOME TAX");
        assertThat(html).contains("Acme Myanmar Co., Ltd.");
        assertThat(html).contains("လစာစာရွက်");
    }

    @Test
    void csvExportsPayslipSummary() {
        Payslip payslip = Payslip.fromDraft(UUID.randomUUID(), UUID.randomUUID(), "MMK",
                new PayslipDraft(List.of(), Money.mmk("1000"), Money.mmk("100"), Money.mmk("900"), Money.mmk("30")),
                Instant.parse("2026-04-01T00:00:00Z"));

        String csv = PayslipDocuments.csv(List.of(payslip));

        assertThat(csv).startsWith("payslip_id,employee_id,currency,gross,deductions,net,employer_social_security");
        assertThat(csv).contains(payslip.getId().toString());
        assertThat(csv).contains("1000.00,100.00,900.00,30.00");
    }
}
