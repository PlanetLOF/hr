package com.acme.hr.notification.internal;

import com.acme.hr.payroll.api.PayslipIssued;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Turns domain events into in-app notifications.
 */
@Component
class NotificationEventListener {

    private final NotificationService notifications;

    NotificationEventListener(NotificationService notifications) {
        this.notifications = notifications;
    }

    @ApplicationModuleListener
    void on(PayslipIssued event) {
        notifications.create(event.employeeId().value(),
                "Payslip available",
                "Your payslip for %s to %s is available. Net pay: %s.".formatted(
                        event.periodStart(), event.periodEnd(), event.netAmount()),
                "payslip:" + event.payslipId());
    }
}
