package com.acme.hr.reporting.persistence;

import com.acme.hr.reporting.domain.LeaveUsageEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveUsageEntryRepository extends JpaRepository<LeaveUsageEntry, UUID> {

    Optional<LeaveUsageEntry> findByRequestId(UUID requestId);

    @Query("""
            select u.employeeId as employeeId, u.leaveTypeId as leaveTypeId,
                   u.monthStart as monthStart, sum(u.days) as days
            from LeaveUsageEntry u
            where u.cancelled = false
            group by u.employeeId, u.leaveTypeId, u.monthStart
            order by u.monthStart, u.employeeId
            """)
    List<LeaveUsageTotal> totals();

    interface LeaveUsageTotal {
        UUID getEmployeeId();

        UUID getLeaveTypeId();

        LocalDate getMonthStart();

        BigDecimal getDays();
    }
}
