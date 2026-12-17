package com.acme.hr.payroll.persistence;

import com.acme.hr.payroll.domain.PayRun;
import com.acme.hr.payroll.domain.PayRunStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.UUID;

public interface PayRunRepository extends JpaRepository<PayRun, UUID> {

    boolean existsByPeriodStartAndPeriodEnd(LocalDate periodStart, LocalDate periodEnd);

    Page<PayRun> findByStatus(PayRunStatus status, Pageable pageable);
}
