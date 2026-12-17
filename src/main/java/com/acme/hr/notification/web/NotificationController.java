package com.acme.hr.notification.web;

import com.acme.hr.notification.internal.NotificationService;
import com.acme.hr.shared.security.CurrentEmployeeAccess;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notifications;
    private final CurrentEmployeeAccess access;

    public NotificationController(NotificationService notifications, CurrentEmployeeAccess access) {
        this.notifications = notifications;
        this.access = access;
    }

    /**
     * Lists notifications for an employee. HR admins/managers may list any employee;
     * other authenticated users may only list their own notifications (resolved by
     * matching principal name to employee email).
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('HR_ADMIN','MANAGER','EMPLOYEE')")
    public List<NotificationView> list(@RequestParam UUID employeeId, Authentication authentication) {
        access.requireAccess(employeeId, authentication);
        return notifications.forEmployee(employeeId).stream().map(NotificationView::from).toList();
    }

    /** Marks a notification as read. Allowed for the recipient (self) or HR admin/manager. */
    @PostMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('HR_ADMIN','MANAGER','EMPLOYEE')")
    public NotificationView markRead(@PathVariable UUID id, Authentication authentication) {
        var notification = notifications.get(id);
        access.requireRecipientAccess(notification.getRecipientEmployeeId(), authentication);
        return NotificationView.from(notifications.markRead(id));
    }
}
