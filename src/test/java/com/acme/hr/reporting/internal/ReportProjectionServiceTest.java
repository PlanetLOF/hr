package com.acme.hr.reporting.internal;

import com.acme.hr.employees.api.EmployeeApi;
import com.acme.hr.reporting.domain.HeadcountSnapshot;
import com.acme.hr.reporting.domain.LeaveUsageEntry;
import com.acme.hr.reporting.domain.PayrollCost;
import com.acme.hr.reporting.persistence.HeadcountSnapshotRepository;
import com.acme.hr.reporting.persistence.LeaveUsageEntryRepository;
import com.acme.hr.reporting.persistence.PayrollCostRepository;
import com.acme.hr.shared.id.EmployeeId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportProjectionServiceTest {

    @Mock HeadcountSnapshotRepository headcount;
    @Mock LeaveUsageEntryRepository leaveUsage;
    @Mock PayrollCostRepository payrollCosts;
    @Mock EmployeeApi employees;

    ReportProjectionService service;

    @BeforeEach
    void setUp() {
        service = new ReportProjectionService(headcount, leaveUsage, payrollCosts, employees);
    }

    @Test
    void refreshHeadcountCreatesSnapshotWhenMissing() {
        when(employees.listActiveEmployeeIds()).thenReturn(List.of(EmployeeId.random(), EmployeeId.random()));
        when(headcount.findByAsOfDate(LocalDate.parse("2026-04-01"))).thenReturn(Optional.empty());
        when(headcount.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));

        HeadcountSnapshot snapshot = service.refreshHeadcount(LocalDate.parse("2026-04-01"));

        assertThat(snapshot.getActiveCount()).isEqualTo(2);
        assertThat(snapshot.getAsOfDate()).isEqualTo(LocalDate.parse("2026-04-01"));
        verify(headcount).saveAndFlush(any(HeadcountSnapshot.class));
    }

    @Test
    void refreshHeadcountUpdatesExistingSnapshot() {
        HeadcountSnapshot existing = new HeadcountSnapshot(LocalDate.parse("2026-04-01"), 1);
        when(employees.listActiveEmployeeIds()).thenReturn(List.of(EmployeeId.random(), EmployeeId.random(), EmployeeId.random()));
        when(headcount.findByAsOfDate(LocalDate.parse("2026-04-01"))).thenReturn(Optional.of(existing));

        HeadcountSnapshot snapshot = service.refreshHeadcount(LocalDate.parse("2026-04-01"));

        assertThat(snapshot.getActiveCount()).isEqualTo(3);
        verify(headcount, never()).saveAndFlush(any());
    }

    @Test
    void recordLeaveApprovedIsIdempotent() {
        UUID requestId = UUID.randomUUID();
        LeaveUsageEntry existing = new LeaveUsageEntry(requestId, UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.parse("2026-04-01"), new BigDecimal("2.0"));
        when(leaveUsage.findByRequestId(requestId)).thenReturn(Optional.of(existing));

        LeaveUsageEntry result = service.recordLeaveApproved(requestId, UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.parse("2026-04-10"), new BigDecimal("2.0"));

        assertThat(result).isSameAs(existing);
        verify(leaveUsage, never()).save(any());
    }

    @Test
    void recordLeaveCancelledMarksEntry() {
        UUID requestId = UUID.randomUUID();
        LeaveUsageEntry entry = new LeaveUsageEntry(requestId, UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.parse("2026-04-01"), new BigDecimal("1.0"));
        when(leaveUsage.findByRequestId(requestId)).thenReturn(Optional.of(entry));

        service.recordLeaveCancelled(requestId);

        assertThat(entry.isCancelled()).isTrue();
    }

    @Test
    void recordPayRunCompletedIsIdempotent() {
        UUID payRunId = UUID.randomUUID();
        PayrollCost existing = new PayrollCost(payRunId, LocalDate.parse("2026-03-01"),
                LocalDate.parse("2026-03-31"), 2, new BigDecimal("1000.00"));
        when(payrollCosts.findByPayRunId(payRunId)).thenReturn(Optional.of(existing));

        PayrollCost result = service.recordPayRunCompleted(payRunId, LocalDate.parse("2026-03-01"),
                LocalDate.parse("2026-03-31"), 2, new BigDecimal("1000.00"));

        assertThat(result).isSameAs(existing);
        verify(payrollCosts, never()).save(any());
    }
}
