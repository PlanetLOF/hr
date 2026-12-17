package com.acme.hr.notification.web;

import com.acme.hr.notification.domain.Notification;
import com.acme.hr.notification.internal.NotificationService;
import com.acme.hr.shared.security.CurrentEmployeeAccess;
import com.acme.hr.shared.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@Import({SecurityConfig.class, com.acme.hr.shared.error.GlobalExceptionHandler.class})
class NotificationControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean NotificationService notifications;
    @MockitoBean CurrentEmployeeAccess access;

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeCanListOwnNotifications() throws Exception {
        UUID employeeId = UUID.randomUUID();
        when(access.canAccessEmployee(eq(employeeId), any())).thenReturn(true);
        when(notifications.forEmployee(employeeId)).thenReturn(List.of(
                new Notification(employeeId, "T", "B", "ref-1")));

        mvc.perform(get("/api/v1/notifications").param("employeeId", employeeId.toString()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeCannotListOtherEmployeesNotifications() throws Exception {
        UUID otherId = UUID.randomUUID();
        doThrow(new org.springframework.security.access.AccessDeniedException("no"))
                .when(access).requireAccess(eq(otherId), any());

        mvc.perform(get("/api/v1/notifications").param("employeeId", otherId.toString()))
                .andExpect(status().isForbidden());

        verify(notifications, never()).forEmployee(any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeCannotMarkOtherEmployeesNotificationRead() throws Exception {
        UUID notificationId = UUID.randomUUID();
        UUID otherEmployee = UUID.randomUUID();
        Notification notification = new Notification(otherEmployee, "T", "B", "ref-2");
        when(notifications.get(notificationId)).thenReturn(notification);
        doThrow(new org.springframework.security.access.AccessDeniedException("no"))
                .when(access).requireRecipientAccess(eq(otherEmployee), any());

        mvc.perform(post("/api/v1/notifications/{id}/read", notificationId))
                .andExpect(status().isForbidden());

        verify(notifications, never()).markRead(notificationId);
    }

    @Test
    @WithMockUser(roles = "HR_ADMIN")
    void hrAdminCanListAnyEmployeeNotifications() throws Exception {
        UUID employeeId = UUID.randomUUID();
        when(notifications.forEmployee(employeeId)).thenReturn(List.of());

        mvc.perform(get("/api/v1/notifications").param("employeeId", employeeId.toString()))
                .andExpect(status().isOk());
    }
}
