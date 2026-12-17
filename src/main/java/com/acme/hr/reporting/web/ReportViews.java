package com.acme.hr.reporting.web;

import com.acme.hr.reporting.domain.HeadcountSnapshot;
import com.acme.hr.reporting.domain.PayrollCost;
import com.acme.hr.reporting.persistence.LeaveUsageEntryRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * HTTP response payloads for the Reporting module.
 */
public final class ReportViews {

    private ReportViews() {
    }

    public record HeadcountView(LocalDate asOfDate, int activeCount) {

        public static HeadcountView from(HeadcountSnapshot snapshot) {
            return new HeadcountView(snapshot.getAsOfDate(), snapshot.getActiveCount());
        }
    }

    public record LeaveUsageView(UUID employeeId, UUID leaveTypeId, LocalDate monthStart,
                                 BigDecimal days) {

        public static LeaveUsageView from(LeaveUsageEntryRepository.LeaveUsageTotal total) {
            return new LeaveUsageView(total.getEmployeeId(), total.getLeaveTypeId(),
                    total.getMonthStart(), total.getDays());
        }
    }

    public record PayrollCostView(UUID payRunId, LocalDate periodStart, LocalDate periodEnd,
                                  int payslipCount, BigDecimal totalNet) {

        public static PayrollCostView from(PayrollCost cost) {
            return new PayrollCostView(cost.getPayRunId(), cost.getPeriodStart(),
                    cost.getPeriodEnd(), cost.getPayslipCount(), cost.getTotalNet());
        }
    }
}
