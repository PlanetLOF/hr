package com.acme.hr.payroll.internal;

import com.acme.hr.payroll.domain.AttendanceInput;
import com.acme.hr.payroll.domain.LeaveInput;
import com.acme.hr.payroll.persistence.AttendanceInputRepository;
import com.acme.hr.payroll.persistence.LeaveInputRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Stores inputs received from Attendance and Time Off, and derives the
 * values a pay run needs. Recording is idempotent per source id.
 */
@Service
@Transactional
public class PayrollInputService {

    private final AttendanceInputRepository attendanceInputs;
    private final LeaveInputRepository leaveInputs;

    public PayrollInputService(AttendanceInputRepository attendanceInputs,
                               LeaveInputRepository leaveInputs) {
        this.attendanceInputs = attendanceInputs;
        this.leaveInputs = leaveInputs;
    }

    public AttendanceInput recordAttendance(UUID timesheetId, UUID employeeId, LocalDate periodStart,
                                            LocalDate periodEnd, int workedMinutes,
                                            int overtimeMinutes, BigDecimal absenceDays) {
        return attendanceInputs.findByTimesheetId(timesheetId)
                .orElseGet(() -> attendanceInputs.save(new AttendanceInput(timesheetId, employeeId,
                        periodStart, periodEnd, workedMinutes, overtimeMinutes, absenceDays,
                        Instant.now())));
    }

    public LeaveInput recordLeave(UUID requestId, UUID employeeId, LocalDate startDate,
                                  LocalDate endDate, BigDecimal days, boolean paid) {
        return leaveInputs.findByRequestId(requestId)
                .orElseGet(() -> leaveInputs.save(new LeaveInput(requestId, employeeId, startDate,
                        endDate, days, paid, Instant.now())));
    }

    public void cancelLeave(UUID requestId) {
        leaveInputs.findByRequestId(requestId).ifPresent(LeaveInput::cancel);
    }

    @Transactional(readOnly = true)
    public int overtimeMinutes(UUID employeeId, LocalDate periodStart, LocalDate periodEnd) {
        return attendanceInputs
                .findByEmployeeIdAndPeriodStartGreaterThanEqualAndPeriodEndLessThanEqual(
                        employeeId, periodStart, periodEnd)
                .stream()
                .mapToInt(AttendanceInput::getOvertimeMinutes)
                .sum();
    }

    /**
     * Unpaid leave days (weekdays) overlapping the pay period.
     */
    @Transactional(readOnly = true)
    public BigDecimal unpaidLeaveDays(UUID employeeId, LocalDate periodStart, LocalDate periodEnd) {
        return leaveInputs
                .findByEmployeeIdAndCancelledFalseAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        employeeId, periodEnd, periodStart)
                .stream()
                .filter(input -> !input.isPaid())
                .map(input -> {
                    LocalDate start = input.getStartDate().isAfter(periodStart)
                            ? input.getStartDate() : periodStart;
                    LocalDate end = input.getEndDate().isBefore(periodEnd)
                            ? input.getEndDate() : periodEnd;
                    return weekdaysBetween(start, end);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public List<AttendanceInput> attendanceInputs(UUID employeeId) {
        return attendanceInputs.findByEmployeeIdOrderByPeriodStartDesc(employeeId);
    }

    @Transactional(readOnly = true)
    public List<LeaveInput> leaveInputs(UUID employeeId) {
        return leaveInputs.findByEmployeeIdOrderByStartDateDesc(employeeId);
    }

    private static BigDecimal weekdaysBetween(LocalDate start, LocalDate end) {
        int days = 0;
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY
                    && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                days++;
            }
        }
        return BigDecimal.valueOf(days);
    }
}
