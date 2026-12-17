package com.acme.hr.reporting.internal;

import com.acme.hr.employees.api.EmployeeApi;
import com.acme.hr.reporting.domain.HeadcountSnapshot;
import com.acme.hr.reporting.domain.LeaveUsageEntry;
import com.acme.hr.reporting.domain.PayrollCost;
import com.acme.hr.reporting.persistence.HeadcountSnapshotRepository;
import com.acme.hr.reporting.persistence.LeaveUsageEntryRepository;
import com.acme.hr.reporting.persistence.PayrollCostRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Maintains the reporting read models. Every update is keyed by a
 * source id, so redelivered events are no-ops.
 */
@Service
@Transactional
public class ReportProjectionService {

    private final HeadcountSnapshotRepository headcount;
    private final LeaveUsageEntryRepository leaveUsage;
    private final PayrollCostRepository payrollCosts;
    private final EmployeeApi employees;

    public ReportProjectionService(HeadcountSnapshotRepository headcount,
                                   LeaveUsageEntryRepository leaveUsage,
                                   PayrollCostRepository payrollCosts,
                                   EmployeeApi employees) {
        this.headcount = headcount;
        this.leaveUsage = leaveUsage;
        this.payrollCosts = payrollCosts;
        this.employees = employees;
    }

    /**
     * Recomputes headcount from the source of truth for the given date.
     * Self-healing and safe under event redelivery (same-day upsert).
     * Synchronized to avoid unique-constraint races from concurrent events.
     */
    public synchronized HeadcountSnapshot refreshHeadcount(LocalDate asOfDate) {
        int activeCount = employees.listActiveEmployeeIds().size();
        return headcount.findByAsOfDate(asOfDate)
                .map(snapshot -> {
                    snapshot.updateCount(activeCount);
                    return snapshot;
                })
                .orElseGet(() -> {
                    try {
                        return headcount.saveAndFlush(new HeadcountSnapshot(asOfDate, activeCount));
                    } catch (DataIntegrityViolationException e) {
                        // Concurrent insert for the same day: update the existing row.
                        HeadcountSnapshot existing = headcount.findByAsOfDate(asOfDate).orElseThrow();
                        existing.updateCount(activeCount);
                        return existing;
                    }
                });
    }

    public LeaveUsageEntry recordLeaveApproved(UUID requestId, UUID employeeId, UUID leaveTypeId,
                                               LocalDate startDate, BigDecimal days) {
        return leaveUsage.findByRequestId(requestId)
                .orElseGet(() -> leaveUsage.save(new LeaveUsageEntry(requestId, employeeId,
                        leaveTypeId, startDate.withDayOfMonth(1), days)));
    }

    public void recordLeaveCancelled(UUID requestId) {
        leaveUsage.findByRequestId(requestId).ifPresent(LeaveUsageEntry::cancel);
    }

    public PayrollCost recordPayRunCompleted(UUID payRunId, LocalDate periodStart,
                                             LocalDate periodEnd, int payslipCount,
                                             BigDecimal totalNet) {
        return payrollCosts.findByPayRunId(payRunId)
                .orElseGet(() -> payrollCosts.save(new PayrollCost(payRunId, periodStart,
                        periodEnd, payslipCount, totalNet)));
    }
}
