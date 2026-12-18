package com.acme.hr.attendance.internal;

import com.acme.hr.attendance.domain.AttendanceTime;
import com.acme.hr.attendance.domain.ClockEvent;
import com.acme.hr.attendance.domain.ClockEventType;
import com.acme.hr.attendance.persistence.ClockEventRepository;
import com.acme.hr.employees.api.EmployeeApi;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.id.EmployeeId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Records clock-in/clock-out events, enforcing that they alternate
 * and arrive in chronological order.
 */
@Service
@Transactional
public class ClockEventService {

    private final ClockEventRepository clockEvents;
    private final EmployeeApi employees;

    public ClockEventService(ClockEventRepository clockEvents, EmployeeApi employees) {
        this.clockEvents = clockEvents;
        this.employees = employees;
    }

    public ClockEvent record(UUID employeeId, ClockEventType eventType, Instant occurredAt,
                             String note) {
        if (!employees.isActiveEmployee(EmployeeId.of(employeeId))) {
            throw new BusinessRuleException("Employee %s is not active".formatted(employeeId));
        }
        Optional<ClockEvent> last = clockEvents.findFirstByEmployeeIdOrderByOccurredAtDesc(employeeId);
        if (last.isPresent()) {
            ClockEvent previous = last.get();
            if (previous.getEventType() == eventType) {
                throw new BusinessRuleException("Employee already clocked %s at %s"
                        .formatted(eventType == ClockEventType.CLOCK_IN ? "in" : "out",
                                previous.getOccurredAt()));
            }
            if (occurredAt.isBefore(previous.getOccurredAt())) {
                throw new BusinessRuleException("Event time is before the previous event");
            }
        } else if (eventType == ClockEventType.CLOCK_OUT) {
            throw new BusinessRuleException("Cannot clock out before clocking in");
        }
        return clockEvents.save(new ClockEvent(employeeId, eventType, occurredAt, "WEB", note));
    }

    @Transactional(readOnly = true)
    public List<ClockEvent> list(UUID employeeId, LocalDate from, LocalDate to) {
        Instant start = from.atStartOfDay(AttendanceTime.ZONE).toInstant();
        Instant end = to.plusDays(1).atStartOfDay(AttendanceTime.ZONE).toInstant();
        return clockEvents
                .findByEmployeeIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAt(
                        employeeId, start, end);
    }

    /** All clock events for today (office time zone), ordered by time. */
    @Transactional(readOnly = true)
    public List<ClockEvent> today() {
        LocalDate today = LocalDate.now(AttendanceTime.ZONE);
        Instant start = today.atStartOfDay(AttendanceTime.ZONE).toInstant();
        Instant end = today.plusDays(1).atStartOfDay(AttendanceTime.ZONE).toInstant();
        return clockEvents
                .findByOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAt(start, end);
    }
}
