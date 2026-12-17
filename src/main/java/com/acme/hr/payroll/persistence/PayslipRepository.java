package com.acme.hr.payroll.persistence;

import com.acme.hr.payroll.domain.Payslip;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PayslipRepository extends JpaRepository<Payslip, UUID> {

    @EntityGraph(attributePaths = "lines")
    List<Payslip> findByPayRunId(UUID payRunId);

    @Query("select p from Payslip p left join fetch p.lines where p.id = :id")
    Optional<Payslip> findWithLinesById(@Param("id") UUID id);

    @Query("""
            select count(p) as payslipCount, coalesce(sum(p.netAmount), 0) as totalNet
            from Payslip p
            where p.payRunId = :payRunId
            """)
    PayRunTotals totalsFor(@Param("payRunId") UUID payRunId);

    interface PayRunTotals {
        long getPayslipCount();

        BigDecimal getTotalNet();
    }
}
