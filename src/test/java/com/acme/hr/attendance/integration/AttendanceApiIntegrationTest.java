package com.acme.hr.attendance.integration;

import com.acme.hr.attendance.internal.AbsenceService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AttendanceApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AbsenceService absenceService;

    @Test
    void timesheetLifecycleWithHolidayAndOvertime() throws Exception {
        UUID employeeId = hireEmployee("E101");
        setSchedule(employeeId, 480, "2026-03-01");
        createHoliday("2026-03-03", "Test holiday");

        // Monday and Tuesday, 09:00-17:00 Asia/Yangon (UTC+06:30) each day.
        clock(employeeId, "CLOCK_IN", "2026-03-02T02:30:00Z");
        clock(employeeId, "CLOCK_OUT", "2026-03-02T10:30:00Z");
        clock(employeeId, "CLOCK_IN", "2026-03-03T02:30:00Z");
        clock(employeeId, "CLOCK_OUT", "2026-03-03T10:30:00Z");

        UUID timesheetId = generateTimesheet(employeeId, "2026-03-02", "2026-03-03");

        // 960 worked; Tuesday is a holiday so only one scheduled day (480) -> 480 overtime.
        mockMvc.perform(authed(get("/api/v1/attendance/timesheets/{id}", timesheetId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workedMinutes").value(960))
                .andExpect(jsonPath("$.scheduledMinutes").value(480))
                .andExpect(jsonPath("$.overtimeMinutes").value(480))
                .andExpect(jsonPath("$.status").value("DRAFT"));

        mockMvc.perform(authed(post("/api/v1/attendance/timesheets/{id}/submit", timesheetId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"));

        mockMvc.perform(authed(post("/api/v1/attendance/timesheets/{id}/approve", timesheetId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.approvedBy").value("admin"));
    }

    @Test
    void duplicateTimesheetForPeriodIsRejected() throws Exception {
        UUID employeeId = hireEmployee("E102");
        generateTimesheet(employeeId, "2026-03-02", "2026-03-06");

        mockMvc.perform(authed(post("/api/v1/attendance/timesheets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeId": "%s", "periodStart": "2026-03-02", "periodEnd": "2026-03-06"}
                                """.formatted(employeeId))))
                .andExpect(status().isConflict());
    }

    @Test
    void clockOutWithoutClockInIsRejected() throws Exception {
        UUID employeeId = hireEmployee("E103");

        mockMvc.perform(authed(post("/api/v1/attendance/clock-events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeId": "%s", "eventType": "CLOCK_OUT", "occurredAt": "2026-03-02T10:30:00Z"}
                                """.formatted(employeeId))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cannot clock out before clocking in"));
    }

    @Test
    void duplicateHolidayIsRejected() throws Exception {
        createHoliday("2026-04-13", "Thingyan");

        mockMvc.perform(authed(post("/api/v1/attendance/holidays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"holidayDate": "2026-04-13", "name": "Thingyan day 2"}
                                """)))
                .andExpect(status().isConflict());
    }

    @Test
    void absenceMirrorsApprovedLeaveAndCancellation() {
        UUID employeeId = UUID.randomUUID();
        UUID leaveTypeId = UUID.randomUUID();
        UUID requestId = UUID.randomUUID();
        LocalDate start = LocalDate.of(2026, 3, 2);
        LocalDate end = LocalDate.of(2026, 3, 6);

        absenceService.record(requestId, employeeId, leaveTypeId, start, end,
                BigDecimal.valueOf(5), true);
        // Idempotent per request id.
        absenceService.record(requestId, employeeId, leaveTypeId, start, end,
                BigDecimal.valueOf(5), true);

        assertThat(absenceService.forEmployee(employeeId)).hasSize(1);
        assertThat(absenceService.overlapDays(employeeId, LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 31))).isEqualByComparingTo("5");

        absenceService.cancel(requestId);

        assertThat(absenceService.overlapDays(employeeId, LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 31))).isEqualByComparingTo("0");
    }

    @Test
    void meReportsPrincipalRolesAndEmployeeLink() throws Exception {
        mockMvc.perform(authed(get("/api/v1/me")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.roles", hasItem("ROLE_HR_ADMIN")))
                .andExpect(jsonPath("$.employeeId").value(nullValue()));
    }

    @Test
    void todayShowsLatestClockEventPerEmployee() throws Exception {
        UUID employeeId = hireEmployee("E104");
        ZoneId zone = ZoneId.of("Asia/Yangon");
        LocalDate today = LocalDate.now(zone);
        clock(employeeId, "CLOCK_IN", today.atTime(9, 0).atZone(zone).toInstant().toString());
        clock(employeeId, "CLOCK_OUT", today.atTime(17, 0).atZone(zone).toInstant().toString());

        mockMvc.perform(authed(get("/api/v1/attendance/today")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.employeeId == '%s')].status".formatted(employeeId),
                        contains("CLOCK_OUT")));
    }

    @Test
    void todayOverviewIsRestrictedToManagersAndAdmins() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/today").with(httpBasic("employee", "employee")))
                .andExpect(status().isForbidden());
    }

    private UUID hireEmployee(String number) throws Exception {
        UUID orgUnitId = postForId("/api/v1/org-units", """
                {"code": "ENG-%s", "name": "Engineering"}
                """.formatted(number));
        UUID positionId = postForId("/api/v1/positions", """
                {"code": "SE-%s", "title": "Software Engineer", "orgUnitId": "%s"}
                """.formatted(number, orgUnitId));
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
                """.formatted(number, number.toLowerCase(), orgUnitId, positionId));
    }

    private void setSchedule(UUID employeeId, int dailyMinutes, String effectiveFrom)
            throws Exception {
        mockMvc.perform(authed(put("/api/v1/attendance/schedules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeId": "%s", "dailyMinutes": %d, "effectiveFrom": "%s"}
                                """.formatted(employeeId, dailyMinutes, effectiveFrom))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dailyMinutes").value(dailyMinutes));
    }

    private void createHoliday(String date, String name) throws Exception {
        postForId("/api/v1/attendance/holidays", """
                {"holidayDate": "%s", "name": "%s"}
                """.formatted(date, name));
    }

    private void clock(UUID employeeId, String eventType, String occurredAt) throws Exception {
        postForId("/api/v1/attendance/clock-events", """
                {"employeeId": "%s", "eventType": "%s", "occurredAt": "%s"}
                """.formatted(employeeId, eventType, occurredAt));
    }

    private UUID generateTimesheet(UUID employeeId, String start, String end) throws Exception {
        return postForId("/api/v1/attendance/timesheets", """
                {"employeeId": "%s", "periodStart": "%s", "periodEnd": "%s"}
                """.formatted(employeeId, start, end));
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
