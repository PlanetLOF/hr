package com.acme.hr.timeoff.persistence;

import com.acme.hr.timeoff.api.TimeOffRequestStatus;
import com.acme.hr.timeoff.domain.TimeOffRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

public interface TimeOffRequestRepository extends JpaRepository<TimeOffRequest, UUID> {

    Page<TimeOffRequest> findByEmployeeId(UUID employeeId, Pageable pageable);

    Page<TimeOffRequest> findByStatus(TimeOffRequestStatus status, Pageable pageable);

    Page<TimeOffRequest> findByEmployeeIdAndStatus(UUID employeeId, TimeOffRequestStatus status,
                                                   Pageable pageable);

    @Query("""
            select coalesce(sum(r.days), 0) from TimeOffRequest r
            where r.employeeId = :employeeId and r.leaveTypeId = :leaveTypeId and r.status = :status
            """)
    BigDecimal sumDays(@Param("employeeId") UUID employeeId,
                       @Param("leaveTypeId") UUID leaveTypeId,
                       @Param("status") TimeOffRequestStatus status);

    @Query("""
            select count(r) from TimeOffRequest r
            where r.employeeId = :employeeId
              and r.status in :statuses
              and r.startDate <= :endDate
              and r.endDate >= :startDate
            """)
    long countOverlapping(@Param("employeeId") UUID employeeId,
                          @Param("startDate") LocalDate startDate,
                          @Param("endDate") LocalDate endDate,
                          @Param("statuses") Collection<TimeOffRequestStatus> statuses);
}
