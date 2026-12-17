package com.acme.hr.attendance.persistence;

import com.acme.hr.attendance.domain.Timesheet;
import com.acme.hr.attendance.domain.TimesheetStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.UUID;

public interface TimesheetRepository extends JpaRepository<Timesheet, UUID> {

    boolean existsByEmployeeIdAndPeriodStartAndPeriodEnd(UUID employeeId, LocalDate periodStart,
                                                         LocalDate periodEnd);

    Page<Timesheet> findByEmployeeId(UUID employeeId, Pageable pageable);

    Page<Timesheet> findByStatus(TimesheetStatus status, Pageable pageable);

    Page<Timesheet> findByEmployeeIdAndStatus(UUID employeeId, TimesheetStatus status, Pageable pageable);
}
