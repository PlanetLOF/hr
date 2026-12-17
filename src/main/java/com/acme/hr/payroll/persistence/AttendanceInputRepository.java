package com.acme.hr.payroll.persistence;

import com.acme.hr.payroll.domain.AttendanceInput;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceInputRepository extends JpaRepository<AttendanceInput, UUID> {

    Optional<AttendanceInput> findByTimesheetId(UUID timesheetId);

    List<AttendanceInput> findByEmployeeIdAndPeriodStartGreaterThanEqualAndPeriodEndLessThanEqual(
            UUID employeeId, LocalDate periodStart, LocalDate periodEnd);

    List<AttendanceInput> findByEmployeeIdOrderByPeriodStartDesc(UUID employeeId);
}
