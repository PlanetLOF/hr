package com.acme.hr.payroll.web;

import com.acme.hr.payroll.domain.AttendanceInput;
import com.acme.hr.payroll.domain.Compensation;
import com.acme.hr.payroll.domain.LeaveInput;
import com.acme.hr.payroll.domain.PayRun;
import com.acme.hr.payroll.domain.PayRunStatus;
import com.acme.hr.payroll.domain.Payslip;
import com.acme.hr.payroll.domain.PayrollComponent;
import com.acme.hr.payroll.domain.SocialSecurityRate;
import com.acme.hr.payroll.domain.TaxBracket;
import com.acme.hr.payroll.persistence.PayslipRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * HTTP response payloads for the Payroll module.
 */
public final class PayrollViews {

    private PayrollViews() {
    }

    public record CompensationView(UUID id, UUID employeeId, BigDecimal baseSalary,
                                   String currency, LocalDate effectiveFrom, LocalDate effectiveTo) {

        public static CompensationView from(Compensation compensation) {
            return new CompensationView(compensation.getId(), compensation.getEmployeeId(),
                    compensation.getBaseSalary(), compensation.getCurrency(),
                    compensation.getEffectiveFrom(), compensation.getEffectiveTo());
        }
    }

    public record TaxBracketView(UUID id, LocalDate effectiveFrom, BigDecimal lowerBound,
                                 BigDecimal upperBound, BigDecimal rate) {

        public static TaxBracketView from(TaxBracket bracket) {
            return new TaxBracketView(bracket.getId(), bracket.getEffectiveFrom(),
                    bracket.getLowerBound(), bracket.getUpperBound(), bracket.getRate());
        }
    }

    public record SocialSecurityRateView(UUID id, LocalDate effectiveFrom, BigDecimal employeeRate,
                                         BigDecimal employerRate, BigDecimal wageCeiling) {

        public static SocialSecurityRateView from(SocialSecurityRate rate) {
            return new SocialSecurityRateView(rate.getId(), rate.getEffectiveFrom(),
                    rate.getEmployeeRate(), rate.getEmployerRate(), rate.getWageCeiling());
        }
    }

    public record PayRunView(UUID id, LocalDate periodStart, LocalDate periodEnd, PayRunStatus status,
                             BigDecimal overtimeMultiplier, Instant calculatedAt, String approvedBy,
                             Instant approvedAt, Instant paidAt, Instant closedAt,
                             long payslipCount, BigDecimal totalNet) {

        public static PayRunView from(PayRun run, PayslipRepository.PayRunTotals totals) {
            return new PayRunView(run.getId(), run.getPeriodStart(), run.getPeriodEnd(),
                    run.getStatus(), run.getOvertimeMultiplier(), run.getCalculatedAt(),
                    run.getApprovedBy(), run.getApprovedAt(), run.getPaidAt(), run.getClosedAt(),
                    totals.getPayslipCount(), totals.getTotalNet());
        }
    }

    public record PayslipView(UUID id, UUID payRunId, UUID employeeId, String currency,
                              BigDecimal grossAmount, BigDecimal deductions, BigDecimal netAmount,
                              BigDecimal employerSocialSecurity, Instant generatedAt,
                              List<PayslipLineView> lines) {

        public static PayslipView from(Payslip payslip) {
            return new PayslipView(payslip.getId(), payslip.getPayRunId(),
                    payslip.getEmployeeId(), payslip.getCurrency(), payslip.getGrossAmount(),
                    payslip.getDeductions(), payslip.getNetAmount(),
                    payslip.getEmployerSocialSecurity(), payslip.getGeneratedAt(),
                    payslip.getLines().stream().map(PayslipLineView::from).toList());
        }
    }

    public record PayslipLineView(UUID id, PayrollComponent component, String description,
                                  BigDecimal amount) {

        static PayslipLineView from(com.acme.hr.payroll.domain.PayslipLine line) {
            return new PayslipLineView(line.getId(), line.getComponent(),
                    line.getDescription(), line.getAmount());
        }
    }

    public record AttendanceInputView(UUID id, UUID timesheetId, UUID employeeId,
                                      LocalDate periodStart, LocalDate periodEnd,
                                      int workedMinutes, int overtimeMinutes,
                                      BigDecimal absenceDays, Instant receivedAt) {

        public static AttendanceInputView from(AttendanceInput input) {
            return new AttendanceInputView(input.getId(), input.getTimesheetId(),
                    input.getEmployeeId(), input.getPeriodStart(), input.getPeriodEnd(),
                    input.getWorkedMinutes(), input.getOvertimeMinutes(),
                    input.getAbsenceDays(), input.getReceivedAt());
        }
    }

    public record LeaveInputView(UUID id, UUID requestId, UUID employeeId, LocalDate startDate,
                                 LocalDate endDate, BigDecimal days, boolean paid,
                                 boolean cancelled, Instant receivedAt) {

        public static LeaveInputView from(LeaveInput input) {
            return new LeaveInputView(input.getId(), input.getRequestId(), input.getEmployeeId(),
                    input.getStartDate(), input.getEndDate(), input.getDays(), input.isPaid(),
                    input.isCancelled(), input.getReceivedAt());
        }
    }

    public record EmployeeInputsView(UUID employeeId, List<AttendanceInputView> attendance,
                                     List<LeaveInputView> leave) {
    }
}
