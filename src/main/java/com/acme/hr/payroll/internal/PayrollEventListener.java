package com.acme.hr.payroll.internal;

import com.acme.hr.attendance.api.TimesheetApproved;
import com.acme.hr.timeoff.api.TimeOffApproved;
import com.acme.hr.timeoff.api.TimeOffCancelled;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Imports approved attendance and leave through the durable event
 * registry (transactional outbox). Every handler is idempotent.
 */
@Component
class PayrollEventListener {

    private final PayrollInputService inputs;

    PayrollEventListener(PayrollInputService inputs) {
        this.inputs = inputs;
    }

    @ApplicationModuleListener
    void on(TimesheetApproved event) {
        inputs.recordAttendance(event.timesheetId(), event.employeeId().value(),
                event.periodStart(), event.periodEnd(), event.workedMinutes(),
                event.overtimeMinutes(), event.absenceDays());
    }

    @ApplicationModuleListener
    void on(TimeOffApproved event) {
        inputs.recordLeave(event.requestId(), event.employeeId().value(), event.startDate(),
                event.endDate(), event.days(), event.paid());
    }

    @ApplicationModuleListener
    void on(TimeOffCancelled event) {
        inputs.cancelLeave(event.requestId());
    }
}
