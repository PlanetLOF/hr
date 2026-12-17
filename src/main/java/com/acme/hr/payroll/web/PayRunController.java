package com.acme.hr.payroll.web;

import com.acme.hr.payroll.domain.PayRun;
import com.acme.hr.payroll.domain.PayRunStatus;
import com.acme.hr.payroll.internal.PayRunService;
import com.acme.hr.shared.web.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll/pay-runs")
@Validated
public class PayRunController {

    private static final BigDecimal DEFAULT_OVERTIME_MULTIPLIER = new BigDecimal("2.00");

    private final PayRunService payRuns;

    public PayRunController(PayRunService payRuns) {
        this.payRuns = payRuns;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'PAYROLL_ADMIN')")
    public PayrollViews.PayRunView open(@Valid @RequestBody PayrollRequests.OpenPayRun request) {
        BigDecimal multiplier = request.overtimeMultiplier() == null
                ? DEFAULT_OVERTIME_MULTIPLIER : request.overtimeMultiplier();
        PayRun run = payRuns.open(request.periodStart(), request.periodEnd(), multiplier);
        return PayrollViews.PayRunView.from(run, payRuns.totals(run.getId()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HR_ADMIN','PAYROLL_ADMIN')")
    public PageResponse<PayrollViews.PayRunView> list(
            @RequestParam(required = false) PayRunStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(payRuns.list(status, page, size)
                .map(run -> PayrollViews.PayRunView.from(run, payRuns.totals(run.getId()))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR_ADMIN','PAYROLL_ADMIN')")
    public PayrollViews.PayRunView get(@PathVariable UUID id) {
        PayRun run = payRuns.get(id);
        return PayrollViews.PayRunView.from(run, payRuns.totals(id));
    }

    @PostMapping("/{id}/calculate")
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'PAYROLL_ADMIN')")
    public PayrollViews.PayRunView calculate(@PathVariable UUID id) {
        PayRun run = payRuns.calculate(id);
        return PayrollViews.PayRunView.from(run, payRuns.totals(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'PAYROLL_ADMIN')")
    public PayrollViews.PayRunView approve(@PathVariable UUID id, Authentication authentication) {
        PayRun run = payRuns.approve(id, authentication.getName());
        return PayrollViews.PayRunView.from(run, payRuns.totals(id));
    }

    @PostMapping("/{id}/mark-paid")
    @PreAuthorize("hasRole('PAYROLL_ADMIN')")
    public PayrollViews.PayRunView markPaid(@PathVariable UUID id) {
        PayRun run = payRuns.markPaid(id);
        return PayrollViews.PayRunView.from(run, payRuns.totals(id));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasRole('PAYROLL_ADMIN')")
    public PayrollViews.PayRunView close(@PathVariable UUID id) {
        PayRun run = payRuns.close(id);
        return PayrollViews.PayRunView.from(run, payRuns.totals(id));
    }

    @GetMapping("/{id}/payslips")
    @PreAuthorize("hasAnyRole('HR_ADMIN','PAYROLL_ADMIN')")
    public List<PayrollViews.PayslipView> payslips(@PathVariable UUID id) {
        return payRuns.payslips(id).stream().map(PayrollViews.PayslipView::from).toList();
    }

    @GetMapping(value = "/{id}/payslips.csv", produces = "text/csv")
    @PreAuthorize("hasAnyRole('HR_ADMIN','PAYROLL_ADMIN')")
    public ResponseEntity<String> payslipsCsv(@PathVariable UUID id) {
        payRuns.get(id); // ensure 404 for unknown run
        String csv = PayslipDocuments.csv(payRuns.payslips(id));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"pay-run-" + id + "-payslips.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
