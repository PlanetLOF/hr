package com.acme.hr.payroll.persistence;

import com.acme.hr.payroll.domain.Compensation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface CompensationRepository extends JpaRepository<Compensation, UUID> {

    List<Compensation> findByEmployeeIdOrderByEffectiveFromDesc(UUID employeeId);

    @Query("""
            select c from Compensation c
            where c.effectiveFrom <= :periodEnd
              and (c.effectiveTo is null or c.effectiveTo >= :periodStart)
            order by c.employeeId, c.effectiveFrom
            """)
    List<Compensation> findActiveInPeriod(@Param("periodStart") LocalDate periodStart,
                                          @Param("periodEnd") LocalDate periodEnd);
}
