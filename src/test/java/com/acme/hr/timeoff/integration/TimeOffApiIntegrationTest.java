package com.acme.hr.timeoff.integration;

import com.acme.hr.timeoff.internal.LeaveAccrualService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full-stack Time Off workflow against PostgreSQL, crossing into the
 * Employees module for employee master data.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TimeOffApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LeaveAccrualService accrualService;

    @Test
    void leaveRequestLifecycleKeepsBalancesConsistent() throws Exception {
        UUID employeeId = hireEmployee("E001");
        UUID leaveTypeId = createLeaveType("VAC", "Vacation", true, "12");

        adjustLedger(employeeId, leaveTypeId, "10", "2026-01-01");

        mockMvc.perform(authed(get("/api/v1/time-off/employees/{id}/balances", employeeId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].balanceDays").value(10.0))
                .andExpect(jsonPath("$[0].availableDays").value(10.0));

        UUID requestId = submitRequest(employeeId, leaveTypeId, "2026-03-02", "2026-03-06");

        mockMvc.perform(authed(get("/api/v1/time-off/employees/{id}/balances", employeeId)))
                .andExpect(jsonPath("$[0].pendingDays").value(5.0))
                .andExpect(jsonPath("$[0].availableDays").value(5.0));

        mockMvc.perform(authed(post("/api/v1/time-off/requests/{id}/approve", requestId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.days").value(5.0))
                .andExpect(jsonPath("$.decidedBy").value("admin"));

        mockMvc.perform(authed(get("/api/v1/time-off/employees/{id}/balances", employeeId)))
                .andExpect(jsonPath("$[0].balanceDays").value(5.0))
                .andExpect(jsonPath("$[0].pendingDays").value(0.0));

        mockMvc.perform(authed(post("/api/v1/time-off/requests/{id}/cancel", requestId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(authed(get("/api/v1/time-off/employees/{id}/balances", employeeId)))
                .andExpect(jsonPath("$[0].balanceDays").value(10.0));

        mockMvc.perform(authed(get("/api/v1/time-off/requests").param("status", "CANCELLED")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void requestWithoutBalanceIsRejected() throws Exception {
        UUID employeeId = hireEmployee("E002");
        UUID leaveTypeId = createLeaveType("UNPAID", "Unpaid leave", false, "0");

        mockMvc.perform(authed(post("/api/v1/time-off/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeId": "%s", "leaveTypeId": "%s",
                                 "startDate": "2026-03-02", "endDate": "2026-03-03"}
                                """.formatted(employeeId, leaveTypeId))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Business Rule Violation"))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("Insufficient balance")));
    }

    @Test
    void overlappingRequestIsRejected() throws Exception {
        UUID employeeId = hireEmployee("E003");
        UUID leaveTypeId = createLeaveType("SICK", "Sick leave", true, "30");
        adjustLedger(employeeId, leaveTypeId, "20", "2026-01-01");
        submitRequest(employeeId, leaveTypeId, "2026-03-02", "2026-03-06");

        mockMvc.perform(authed(post("/api/v1/time-off/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeId": "%s", "leaveTypeId": "%s",
                                 "startDate": "2026-03-05", "endDate": "2026-03-10"}
                                """.formatted(employeeId, leaveTypeId))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("already covers")));
    }

    @Test
    void monthlyAccrualIsIdempotent() throws Exception {
        UUID employeeId = hireEmployee("E004");
        createLeaveType("ANNUAL", "Annual leave", true, "12");

        int firstRun = accrualService.accrue(LocalDate.of(2026, 3, 1));
        int secondRun = accrualService.accrue(LocalDate.of(2026, 3, 1));

        assertThat(firstRun).isEqualTo(1);
        assertThat(secondRun).isZero();

        mockMvc.perform(authed(get("/api/v1/time-off/employees/{id}/balances", employeeId)))
                .andExpect(jsonPath("$[0].balanceDays").value(1.0));
    }

    private UUID hireEmployee(String employeeNumber) throws Exception {
        UUID orgUnitId = postForId("/api/v1/org-units", """
                {"code": "ENG-%s", "name": "Engineering"}
                """.formatted(employeeNumber));
        UUID positionId = postForId("/api/v1/positions", """
                {"code": "SE-%s", "title": "Software Engineer", "orgUnitId": "%s"}
                """.formatted(employeeNumber, orgUnitId));
        return postForId("/api/v1/employees", """
                {
                  "employeeNumber": "%s",
                  "firstName": "Aung",
                  "lastName": "Kyaw",
                  "email": "%s@example.com",
                  "hireDate": "2026-01-05",
                  "orgUnitId": "%s",
                  "positionId": "%s"
                }
                """.formatted(employeeNumber, employeeNumber.toLowerCase(), orgUnitId, positionId));
    }

    private UUID createLeaveType(String code, String name, boolean paid, String entitlement)
            throws Exception {
        return postForId("/api/v1/time-off/leave-types", """
                {"code": "%s", "name": "%s", "paid": %s, "annualEntitlementDays": %s}
                """.formatted(code, name, paid, entitlement));
    }

    private void adjustLedger(UUID employeeId, UUID leaveTypeId, String days, String effectiveDate)
            throws Exception {
        mockMvc.perform(authed(post("/api/v1/time-off/ledger/adjustments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeId": "%s", "leaveTypeId": "%s", "days": %s,
                                 "effectiveDate": "%s", "note": "Opening balance"}
                                """.formatted(employeeId, leaveTypeId, days, effectiveDate))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entryType").value("ADJUSTMENT"));
    }

    private UUID submitRequest(UUID employeeId, UUID leaveTypeId, String start, String end)
            throws Exception {
        MvcResult result = mockMvc.perform(authed(post("/api/v1/time-off/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeId": "%s", "leaveTypeId": "%s",
                                 "startDate": "%s", "endDate": "%s", "reason": "Test"}
                                """.formatted(employeeId, leaveTypeId, start, end))))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString())
                .get("id").asText());
    }

    private UUID postForId(String url, String json) throws Exception {
        MvcResult result = mockMvc.perform(authed(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString())
                .get("id").asText());
    }

    private static MockHttpServletRequestBuilder authed(MockHttpServletRequestBuilder request) {
        return request.with(httpBasic("admin", "admin"));
    }
}
