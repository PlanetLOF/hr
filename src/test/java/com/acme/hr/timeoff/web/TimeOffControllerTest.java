package com.acme.hr.timeoff.web;

import com.acme.hr.shared.id.EmployeeId;
import com.acme.hr.shared.security.CurrentEmployeeAccess;
import com.acme.hr.shared.security.SecurityConfig;
import com.acme.hr.timeoff.api.TimeOffRequestStatus;
import com.acme.hr.timeoff.api.TimeOffRequestView;
import com.acme.hr.timeoff.internal.TimeOffService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TimeOffController.class)
@Import({SecurityConfig.class, com.acme.hr.shared.error.GlobalExceptionHandler.class})
class TimeOffControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean TimeOffService timeOffService;
    @MockitoBean CurrentEmployeeAccess access;

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeCanReadOwnRequest() throws Exception {
        UUID requestId = UUID.randomUUID();
        UUID employeeId = UUID.randomUUID();
        when(timeOffService.get(requestId)).thenReturn(view(requestId, employeeId));

        mvc.perform(get("/api/v1/time-off/requests/{id}", requestId))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeCannotReadAnotherEmployeesRequest() throws Exception {
        UUID requestId = UUID.randomUUID();
        UUID otherEmployee = UUID.randomUUID();
        when(timeOffService.get(requestId)).thenReturn(view(requestId, otherEmployee));
        doThrow(new AccessDeniedException("no")).when(access).requireAccess(eq(otherEmployee), any());

        mvc.perform(get("/api/v1/time-off/requests/{id}", requestId))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeCannotCancelAnotherEmployeesRequest() throws Exception {
        UUID requestId = UUID.randomUUID();
        UUID otherEmployee = UUID.randomUUID();
        when(timeOffService.get(requestId)).thenReturn(view(requestId, otherEmployee));
        doThrow(new AccessDeniedException("no")).when(access).requireAccess(eq(otherEmployee), any());

        mvc.perform(post("/api/v1/time-off/requests/{id}/cancel", requestId))
                .andExpect(status().isForbidden());

        verify(timeOffService, never()).cancel(any(), any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeCannotReadAnotherEmployeesBalances() throws Exception {
        UUID otherEmployee = UUID.randomUUID();
        doThrow(new AccessDeniedException("no")).when(access).requireAccess(eq(otherEmployee), any());

        mvc.perform(get("/api/v1/time-off/employees/{id}/balances", otherEmployee))
                .andExpect(status().isForbidden());

        verify(timeOffService, never()).balances(any());
    }

    private static TimeOffRequestView view(UUID requestId, UUID employeeId) {
        return new TimeOffRequestView(requestId, EmployeeId.of(employeeId), UUID.randomUUID(),
                LocalDate.parse("2026-03-02"), LocalDate.parse("2026-03-06"),
                new BigDecimal("5"), "Family trip", TimeOffRequestStatus.SUBMITTED,
                Instant.now(), null, null);
    }
}
