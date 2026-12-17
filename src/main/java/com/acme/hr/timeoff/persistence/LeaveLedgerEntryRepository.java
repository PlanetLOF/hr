package com.acme.hr.timeoff.persistence;

import com.acme.hr.timeoff.domain.LeaveLedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface LeaveLedgerEntryRepository extends JpaRepository<LeaveLedgerEntry, UUID> {

    boolean existsByReference(String reference);

    @Query("""
            select coalesce(sum(e.days), 0) from LeaveLedgerEntry e
            where e.employeeId = :employeeId and e.leaveTypeId = :leaveTypeId
            """)
    BigDecimal sumDays(@Param("employeeId") UUID employeeId, @Param("leaveTypeId") UUID leaveTypeId);

    @Query("""
            select e.leaveTypeId as leaveTypeId, coalesce(sum(e.days), 0) as days
            from LeaveLedgerEntry e
            where e.employeeId = :employeeId
            group by e.leaveTypeId
            """)
    List<LeaveTypeTotal> sumDaysByLeaveType(@Param("employeeId") UUID employeeId);

    interface LeaveTypeTotal {
        UUID getLeaveTypeId();

        BigDecimal getDays();
    }
}
