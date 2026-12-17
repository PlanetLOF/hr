package com.acme.hr.notification.web;

import com.acme.hr.notification.internal.NotificationService;
import org.springframework.security.access.prepost.PreAuthorize;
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

    public NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    /**
     * Lists notifications for an employee. Any authenticated employee-role user
     * may call this; without a principal-to-employee mapping the caller-supplied
     * employeeId cannot be ownership-checked here (known limitation).
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('HR_ADMIN','MANAGER','EMPLOYEE')")
    public List<NotificationView> list(@RequestParam UUID employeeId) {
        return notifications.forEmployee(employeeId).stream().map(NotificationView::from).toList();
    }

    /** Marks a notification as read. See list() for the ownership limitation. */
    @PostMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('HR_ADMIN','MANAGER','EMPLOYEE')")
    public NotificationView markRead(@PathVariable UUID id) {
        return NotificationView.from(notifications.markRead(id));
    }
}
