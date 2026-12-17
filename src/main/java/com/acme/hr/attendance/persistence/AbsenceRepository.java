package com.acme.hr.attendance.persistence;

import com.acme.hr.attendance.domain.Absence;
import com.acme.hr.attendance.domain.AbsenceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AbsenceRepository extends JpaRepository<Absence, UUID> {

    Optional<Absence> findByRequestId(UUID requestId);

    List<Absence> findByEmployeeIdOrderByStartDateDesc(UUID employeeId);

    @Query("""
            select a from Absence a
            where a.employeeId = :employeeId
              and a.status = :status
              and a.startDate <= :periodEnd
              and a.endDate >= :periodStart
            """)
    List<Absence> findOverlapping(@Param("employeeId") UUID employeeId,
                                  @Param("periodStart") LocalDate periodStart,
                                  @Param("periodEnd") LocalDate periodEnd,
                                  @Param("status") AbsenceStatus status);
}
