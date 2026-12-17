package com.acme.hr.reporting.web;

import com.acme.hr.reporting.persistence.HeadcountSnapshotRepository;
import com.acme.hr.reporting.persistence.LeaveUsageEntryRepository;
import com.acme.hr.reporting.persistence.PayrollCostRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@Transactional(readOnly = true)
@PreAuthorize("hasAnyRole('HR_ADMIN','PAYROLL_ADMIN','MANAGER')")
public class ReportController {

    private final HeadcountSnapshotRepository headcount;
    private final LeaveUsageEntryRepository leaveUsage;
    private final PayrollCostRepository payrollCosts;

    public ReportController(HeadcountSnapshotRepository headcount,
                            LeaveUsageEntryRepository leaveUsage,
                            PayrollCostRepository payrollCosts) {
        this.headcount = headcount;
        this.leaveUsage = leaveUsage;
        this.payrollCosts = payrollCosts;
    }

    @GetMapping("/headcount")
    public List<ReportViews.HeadcountView> headcount() {
        return headcount.findAllByOrderByAsOfDateDesc().stream()
                .map(ReportViews.HeadcountView::from).toList();
    }

    @GetMapping("/leave-usage")
    public List<ReportViews.LeaveUsageView> leaveUsage() {
        return leaveUsage.totals().stream().map(ReportViews.LeaveUsageView::from).toList();
    }

    @GetMapping("/payroll-costs")
    public List<ReportViews.PayrollCostView> payrollCosts() {
        return payrollCosts.findAllByOrderByPeriodStartDesc().stream()
                .map(ReportViews.PayrollCostView::from).toList();
    }
}
