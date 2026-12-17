package com.acme.hr.payroll.web;

import com.acme.hr.employees.api.EmployeeView;
import com.acme.hr.payroll.domain.Payslip;
import com.acme.hr.payroll.domain.PayslipLine;
import com.acme.hr.payroll.domain.PayrollComponent;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Renders payslips as printable HTML and exports pay run summaries as CSV.
 *
 * <p>Burmese labels are drafts until reviewed by a native speaker.
 */
public final class PayslipDocuments {

    private static final Map<PayrollComponent, String> BURMESE_LABELS = Map.of(
            PayrollComponent.BASE_SALARY, "အခြေခံလစာ",
            PayrollComponent.OVERTIME, "အချိန်ပိုခ",
            PayrollComponent.ALLOWANCE, "ထောက်ပံ့ကြေး",
            PayrollComponent.BONUS, "ဆုကြေး",
            PayrollComponent.UNPAID_LEAVE, "လစာမဲ့ခွင့်",
            PayrollComponent.SOCIAL_SECURITY, "လူမှုဖူလုံရေး",
            PayrollComponent.INCOME_TAX, "ဝင်ငွေခွန်",
            PayrollComponent.OTHER_EARNING, "အခြားဝင်ငွေ",
            PayrollComponent.OTHER_DEDUCTION, "အခြားနုတ်ငွေ");

    private PayslipDocuments() {
    }

    public static String html(Payslip payslip, java.time.LocalDate periodStart,
                              java.time.LocalDate periodEnd, EmployeeView employee, String companyName) {
        String employeeLabel = employee == null
                ? payslip.getEmployeeId().toString()
                : "%s %s (%s)".formatted(employee.firstName(), employee.lastName(),
                        employee.employeeNumber());

        StringBuilder rows = new StringBuilder();
        for (PayslipLine line : payslip.getLines()) {
            String burmese = BURMESE_LABELS.getOrDefault(line.getComponent(), "");
            rows.append("""
                    <tr>
                      <td><strong>%s</strong><br><small lang="my">%s</small></td>
                      <td>%s</td>
                      <td class="amount">%s</td>
                    </tr>
                    """.formatted(escape(line.getComponent().name().replace('_', ' ')),
                    escape(burmese), escape(line.getDescription()), money(line.getAmount())));
        }

        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <title>Payslip %s</title>
                  <style>
                    body { font-family: "Noto Sans", "Myanmar Text", Arial, sans-serif; max-width: 720px;
                           margin: 2rem auto; color: #1f2933; }
                    header { border-bottom: 3px solid #0b5fff; padding-bottom: .75rem; }
                    h1 { margin: 0; font-size: 1.4rem; }
                    .company { color: #52606d; margin-top: .25rem; }
                    .meta { display: grid; grid-template-columns: 1fr 1fr; gap: .5rem 2rem;
                            margin: 1.25rem 0; font-size: .95rem; }
                    .meta span { display: block; color: #7b8794; font-size: .75rem;
                                 text-transform: uppercase; letter-spacing: .04em; }
                    table { width: 100%%; border-collapse: collapse; }
                    th, td { text-align: left; padding: .5rem; border-bottom: 1px solid #e4e7eb; }
                    th { background: #f5f7fa; font-size: .8rem; text-transform: uppercase; }
                    .amount { text-align: right; white-space: nowrap; }
                    .totals { margin-top: 1rem; margin-left: auto; width: 320px; }
                    .totals div { display: flex; justify-content: space-between; padding: .35rem 0; }
                    .totals .net { border-top: 2px solid #1f2933; font-weight: bold; font-size: 1.1rem; }
                    footer { margin-top: 2rem; color: #7b8794; font-size: .75rem; }
                  </style>
                </head>
                <body>
                  <header>
                    <h1>Payslip <span lang="my">· လစာစာရွက်</span></h1>
                    <div class="company">%s</div>
                  </header>
                  <section class="meta">
                    <div><span>Employee</span>%s</div>
                    <div><span>Period</span>%s – %s</div>
                    <div><span>Payslip ID</span>%s</div>
                    <div><span>Currency</span>%s</div>
                  </section>
                  <table>
                    <thead>
                      <tr><th>Component</th><th>Description</th><th class="amount">Amount</th></tr>
                    </thead>
                    <tbody>%s</tbody>
                  </table>
                  <section class="totals">
                    <div><span>Gross pay</span><span>%s</span></div>
                    <div><span>Deductions</span><span>%s</span></div>
                    <div class="net"><span>Net pay <span lang="my">· အသားတင်လစာ</span></span><span>%s</span></div>
                    <div><span>Employer social security</span><span>%s</span></div>
                  </section>
                  <footer>Generated by HR Platform. Amounts in %s.</footer>
                </body>
                </html>
                """.formatted(
                escape(payslip.getId().toString()),
                escape(companyName),
                escape(employeeLabel),
                escape(periodStart == null ? "" : periodStart.toString()),
                escape(periodEnd == null ? "" : periodEnd.toString()),
                escape(payslip.getId().toString()),
                escape(payslip.getCurrency()),
                rows,
                money(payslip.getGrossAmount()),
                money(payslip.getDeductions()),
                money(payslip.getNetAmount()),
                money(payslip.getEmployerSocialSecurity()),
                escape(payslip.getCurrency()));
    }

    public static String csv(List<Payslip> payslips) {
        StringBuilder csv = new StringBuilder(
                "payslip_id,employee_id,currency,gross,deductions,net,employer_social_security\n");
        for (Payslip payslip : payslips) {
            csv.append(payslip.getId()).append(',')
                    .append(payslip.getEmployeeId()).append(',')
                    .append(payslip.getCurrency()).append(',')
                    .append(payslip.getGrossAmount().toPlainString()).append(',')
                    .append(payslip.getDeductions().toPlainString()).append(',')
                    .append(payslip.getNetAmount().toPlainString()).append(',')
                    .append(payslip.getEmployerSocialSecurity().toPlainString())
                    .append('\n');
        }
        return csv.toString();
    }

    private static String money(BigDecimal amount) {
        if (amount == null) {
            return "";
        }
        return NumberFormat.getNumberInstance(Locale.US).format(amount);
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
