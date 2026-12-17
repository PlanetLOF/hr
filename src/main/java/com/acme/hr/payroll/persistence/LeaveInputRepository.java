package com.acme.hr.payroll.persistence;

import com.acme.hr.payroll.domain.LeaveInput;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveInputRepository extends JpaRepository<LeaveInput, UUID> {

    boolean existsByRequestId(UUID requestId);

    Optional<LeaveInput> findByRequestId(UUID requestId);

    List<LeaveInput> findByEmployeeIdAndCancelledFalseAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            UUID employeeId, LocalDate periodEnd, LocalDate periodStart);

    List<LeaveInput> findByEmployeeIdOrderByStartDateDesc(UUID employeeId);
}
