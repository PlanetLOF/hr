package com.acme.hr.attendance.internal;

import com.acme.hr.timeoff.api.TimeOffApproved;
import com.acme.hr.timeoff.api.TimeOffCancelled;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Keeps attendance absences in sync with approved Time Off through the
 * durable event registry (transactional outbox).
 */
@Component
class TimeOffEventListener {

    private final AbsenceService absences;

    TimeOffEventListener(AbsenceService absences) {
        this.absences = absences;
    }

    @ApplicationModuleListener
    void on(TimeOffApproved event) {
        absences.record(event.requestId(), event.employeeId().value(), event.leaveTypeId(),
                event.startDate(), event.endDate(), event.days(), event.paid());
    }

    @ApplicationModuleListener
    void on(TimeOffCancelled event) {
        if (event.wasApproved()) {
            absences.cancel(event.requestId());
        }
    }
}
