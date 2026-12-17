package com.acme.hr.reporting.internal;

import com.acme.hr.employees.api.EmployeeHired;
import com.acme.hr.employees.api.EmployeeTerminated;
import com.acme.hr.payroll.api.PayRunCompleted;
import com.acme.hr.timeoff.api.TimeOffApproved;
import com.acme.hr.timeoff.api.TimeOffCancelled;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Feeds the reporting projections from domain events.
 */
@Component
class ReportingEventListener {

    private static final ZoneId YANGON = ZoneId.of("Asia/Yangon");

    private final ReportProjectionService projections;

    ReportingEventListener(ReportProjectionService projections) {
        this.projections = projections;
    }

    @ApplicationModuleListener
    void on(EmployeeHired event) {
        projections.refreshHeadcount(event.hireDate() != null ? event.hireDate() : LocalDate.now(YANGON));
    }

    @ApplicationModuleListener
    void on(EmployeeTerminated event) {
        projections.refreshHeadcount(event.terminationDate() != null ? event.terminationDate() : LocalDate.now(YANGON));
    }

    @ApplicationModuleListener
    void on(TimeOffApproved event) {
        projections.recordLeaveApproved(event.requestId(), event.employeeId().value(),
                event.leaveTypeId(), event.startDate(), event.days());
    }

    @ApplicationModuleListener
    void on(TimeOffCancelled event) {
        projections.recordLeaveCancelled(event.requestId());
    }

    @ApplicationModuleListener
    void on(PayRunCompleted event) {
        projections.recordPayRunCompleted(event.payRunId(), event.periodStart(),
                event.periodEnd(), event.payslipCount(), event.totalNet().amount());
    }
}
