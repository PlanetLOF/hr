package com.acme.hr.attendance.internal;

import com.acme.hr.attendance.domain.Absence;
import com.acme.hr.attendance.domain.AbsenceStatus;
import com.acme.hr.attendance.domain.WorkingCalendar;
import com.acme.hr.attendance.persistence.AbsenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Mirrors approved Time Off into attendance absences. Recording is
 * idempotent per time-off request.
 */
@Service
@Transactional
public class AbsenceService {

    private final AbsenceRepository absences;

    public AbsenceService(AbsenceRepository absences) {
        this.absences = absences;
    }

    public Absence record(UUID requestId, UUID employeeId, UUID leaveTypeId, LocalDate startDate,
                          LocalDate endDate, BigDecimal days, boolean paid) {
        return absences.findByRequestId(requestId)
                .orElseGet(() -> absences.save(new Absence(requestId, employeeId, leaveTypeId,
                        startDate, endDate, days, paid)));
    }

    public void cancel(UUID requestId) {
        absences.findByRequestId(requestId).ifPresent(Absence::cancel);
    }

    @Transactional(readOnly = true)
    public List<Absence> forEmployee(UUID employeeId) {
        return absences.findByEmployeeIdOrderByStartDateDesc(employeeId);
    }

    /**
     * Working days of active absence overlapping the period.
     */
    @Transactional(readOnly = true)
    public BigDecimal overlapDays(UUID employeeId, LocalDate periodStart, LocalDate periodEnd) {
        return absences.findOverlapping(employeeId, periodStart, periodEnd, AbsenceStatus.ACTIVE).stream()
                .map(absence -> {
                    LocalDate start = absence.getStartDate().isAfter(periodStart)
                            ? absence.getStartDate() : periodStart;
                    LocalDate end = absence.getEndDate().isBefore(periodEnd)
                            ? absence.getEndDate() : periodEnd;
                    return BigDecimal.valueOf(WorkingCalendar.workingDays(start, end, Set.of()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
