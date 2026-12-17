package com.acme.hr.attendance.internal;

import com.acme.hr.attendance.domain.WorkSchedule;
import com.acme.hr.attendance.persistence.WorkScheduleRepository;
import com.acme.hr.employees.api.EmployeeApi;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import com.acme.hr.shared.id.EmployeeId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Effective-dated daily working time per employee.
 */
@Service
@Transactional
public class WorkScheduleService {

    public static final int DEFAULT_DAILY_MINUTES = 8 * 60;

    private final WorkScheduleRepository schedules;
    private final EmployeeApi employees;

    public WorkScheduleService(WorkScheduleRepository schedules, EmployeeApi employees) {
        this.schedules = schedules;
        this.employees = employees;
    }

    public WorkSchedule set(UUID employeeId, int dailyMinutes, LocalDate effectiveFrom) {
        employees.findById(EmployeeId.of(employeeId))
                .orElseThrow(() -> NotFoundException.of("Employee", employeeId));

        schedules.findByEmployeeIdOrderByEffectiveFromDesc(employeeId).stream()
                .filter(schedule -> schedule.getEffectiveTo() == null)
                .findFirst()
                .ifPresent(open -> {
                    if (open.getEffectiveFrom().equals(effectiveFrom)) {
                        throw new BusinessRuleException(
                                "A schedule starting %s already exists".formatted(effectiveFrom));
                    }
                    if (open.getEffectiveFrom().isBefore(effectiveFrom)) {
                        open.close(effectiveFrom.minusDays(1));
                    }
                });
        return schedules.save(new WorkSchedule(employeeId, dailyMinutes, effectiveFrom));
    }

    @Transactional(readOnly = true)
    public List<WorkSchedule> history(UUID employeeId) {
        return schedules.findByEmployeeIdOrderByEffectiveFromDesc(employeeId);
    }

    @Transactional(readOnly = true)
    public int dailyMinutes(UUID employeeId, LocalDate onDate) {
        return schedules.findByEmployeeIdOrderByEffectiveFromDesc(employeeId).stream()
                .filter(schedule -> schedule.isActiveOn(onDate))
                .findFirst()
                .map(WorkSchedule::getDailyMinutes)
                .orElse(DEFAULT_DAILY_MINUTES);
    }
}
