package com.acme.hr.payroll.internal;

import com.acme.hr.payroll.api.PayRunCompleted;
import com.acme.hr.payroll.api.PayslipIssued;
import com.acme.hr.payroll.domain.Compensation;
import com.acme.hr.payroll.domain.PayRun;
import com.acme.hr.payroll.domain.PayRunStatus;
import com.acme.hr.payroll.domain.Payslip;
import com.acme.hr.payroll.domain.PayslipDraft;
import com.acme.hr.payroll.domain.PayrollCalculationInput;
import com.acme.hr.payroll.domain.PayrollCalculator;
import com.acme.hr.payroll.domain.SocialSecurityRate;
import com.acme.hr.payroll.domain.TaxBracket;
import com.acme.hr.payroll.persistence.CompensationRepository;
import com.acme.hr.payroll.persistence.PayRunRepository;
import com.acme.hr.payroll.persistence.PayslipRepository;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import com.acme.hr.shared.id.EmployeeId;
import com.acme.hr.shared.money.Money;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Pay run workflow: open, calculate payslips, approve, mark paid, close.
 */
@Service
@Transactional
public class PayRunService {

    private final PayRunRepository payRuns;
    private final PayslipRepository payslips;
    private final CompensationRepository compensations;
    private final PayrollInputService inputs;
    private final StatutoryConfigService statutory;
    private final PayrollCalculator calculator;
    private final ApplicationEventPublisher events;

    public PayRunService(PayRunRepository payRuns, PayslipRepository payslips,
                         CompensationRepository compensations, PayrollInputService inputs,
                         StatutoryConfigService statutory, PayrollCalculator calculator,
                         ApplicationEventPublisher events) {
        this.payRuns = payRuns;
        this.payslips = payslips;
        this.compensations = compensations;
        this.inputs = inputs;
        this.statutory = statutory;
        this.calculator = calculator;
        this.events = events;
    }

    public PayRun open(LocalDate periodStart, LocalDate periodEnd, BigDecimal overtimeMultiplier) {
        if (payRuns.existsByPeriodStartAndPeriodEnd(periodStart, periodEnd)) {
            throw new BusinessRuleException("A pay run for this period already exists");
        }
        return payRuns.save(PayRun.open(periodStart, periodEnd, overtimeMultiplier));
    }

    public PayRun calculate(UUID payRunId) {
        PayRun run = require(payRunId);
        run.markCalculated(Instant.now());

        List<Payslip> existing = payslips.findByPayRunId(payRunId);
        payslips.deleteAll(existing);

        List<TaxBracket> brackets = statutory.taxBracketsFor(run.getPeriodEnd());
        SocialSecurityRate socialSecurity = statutory.socialSecurityRateFor(run.getPeriodEnd())
                .orElse(null);
        int workingDays = weekdays(run.getPeriodStart(), run.getPeriodEnd());
        if (workingDays == 0) {
            throw new BusinessRuleException("The pay period contains no working days");
        }

        Map<UUID, Compensation> currentPerEmployee =
                compensations.findActiveInPeriod(run.getPeriodStart(), run.getPeriodEnd()).stream()
                        .collect(Collectors.toMap(Compensation::getEmployeeId, c -> c,
                                (earlier, later) -> later));

        Instant now = Instant.now();
        for (Compensation compensation : currentPerEmployee.values()) {
            UUID employeeId = compensation.getEmployeeId();
            int overtimeMinutes = inputs.overtimeMinutes(employeeId,
                    run.getPeriodStart(), run.getPeriodEnd());
            BigDecimal unpaidDays = inputs.unpaidLeaveDays(employeeId,
                    run.getPeriodStart(), run.getPeriodEnd());

            PayslipDraft draft = calculator.calculate(new PayrollCalculationInput(
                    Money.of(compensation.getBaseSalary(), compensation.getCurrency()),
                    overtimeMinutes, unpaidDays, workingDays, run.getOvertimeMultiplier(),
                    brackets, socialSecurity));
            payslips.save(Payslip.fromDraft(run.getId(), employeeId,
                    compensation.getCurrency(), draft, now));
        }
        return run;
    }

    public PayRun approve(UUID payRunId, String approver) {
        PayRun run = require(payRunId);
        run.approve(approver, Instant.now());

        List<Payslip> slips = payslips.findByPayRunId(payRunId);
        if (slips.isEmpty()) {
            throw new BusinessRuleException("Cannot approve a pay run without payslips");
        }
        Money totalNet = slips.stream()
                .map(slip -> Money.of(slip.getNetAmount(), slip.getCurrency()))
                .reduce(Money.mmk("0"), Money::plus);
        Instant now = Instant.now();
        events.publishEvent(new PayRunCompleted(run.getId(), run.getPeriodStart(),
                run.getPeriodEnd(), slips.size(), totalNet, now));
        slips.forEach(slip -> events.publishEvent(new PayslipIssued(
                EmployeeId.of(slip.getEmployeeId()), slip.getId(), run.getId(),
                run.getPeriodStart(), run.getPeriodEnd(),
                Money.of(slip.getGrossAmount(), slip.getCurrency()),
                Money.of(slip.getNetAmount(), slip.getCurrency()), now)));
        return run;
    }

    public PayRun markPaid(UUID payRunId) {
        PayRun run = require(payRunId);
        run.markPaid(Instant.now());
        return run;
    }

    public PayRun close(UUID payRunId) {
        PayRun run = require(payRunId);
        run.close(Instant.now());
        return run;
    }

    @Transactional(readOnly = true)
    public PayRun get(UUID payRunId) {
        return require(payRunId);
    }

    @Transactional(readOnly = true)
    public Page<PayRun> list(PayRunStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "periodStart"));
        return status == null ? payRuns.findAll(pageable) : payRuns.findByStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public List<Payslip> payslips(UUID payRunId) {
        require(payRunId);
        return payslips.findByPayRunId(payRunId);
    }

    @Transactional(readOnly = true)
    public Payslip payslip(UUID payslipId) {
        return payslips.findWithLinesById(payslipId)
                .orElseThrow(() -> NotFoundException.of("Payslip", payslipId));
    }

    @Transactional(readOnly = true)
    public PayslipRepository.PayRunTotals totals(UUID payRunId) {
        return payslips.totalsFor(payRunId);
    }

    private PayRun require(UUID payRunId) {
        return payRuns.findById(payRunId)
                .orElseThrow(() -> NotFoundException.of("Pay run", payRunId));
    }

    private static int weekdays(LocalDate start, LocalDate end) {
        int days = 0;
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY
                    && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                days++;
            }
        }
        return days;
    }
}
