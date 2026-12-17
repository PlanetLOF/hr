package com.acme.hr.attendance.persistence;

import com.acme.hr.attendance.domain.WorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, UUID> {

    List<WorkSchedule> findByEmployeeIdOrderByEffectiveFromDesc(UUID employeeId);
}
