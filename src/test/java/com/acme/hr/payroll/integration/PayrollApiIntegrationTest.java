package com.acme.hr.payroll.integration;

import com.acme.hr.payroll.internal.PayrollInputService;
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
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PayrollApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PayrollInputService inputs;

    @Test
    void calculatesApprovesAndClosesPayRun() throws Exception {
        UUID employeeId = hireEmployee("E201");
        setCompensation(employeeId, "1000000", "2026-03-01");
        addTaxBracket("2026-01-01", "0", "4000000", "0");
        addTaxBracket("2026-01-01", "4000000", "8000000", "0.05");
        addTaxBracket("2026-01-01", "8000000", null, "0.10");
        setSocialSecurity("2026-01-01", "0.02", "0.03", "300000");

        // Inputs normally arrive via TimesheetApproved / TimeOffApproved events;
        // event listeners run after commit, so they are recorded directly here.
        inputs.recordAttendance(UUID.randomUUID(), employeeId,
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31), 9600, 600, BigDecimal.ONE);
        inputs.recordLeave(UUID.randomUUID(), employeeId,
                LocalDate.of(2026, 3, 16), LocalDate.of(2026, 3, 17), BigDecimal.valueOf(2), false);

        UUID payRunId = openPayRun("2026-03-01", "2026-03-31", "2.00");

        mockMvc.perform(authed(post("/api/v1/payroll/pay-runs/{id}/calculate", payRunId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CALCULATED"))
                .andExpect(jsonPath("$.payslipCount").value(1))
                .andExpect(jsonPath("$.totalNet").isNumber());

        mockMvc.perform(authed(get("/api/v1/payroll/pay-runs/{id}/payslips", payRunId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lines.length()").value(5))
                .andExpect(jsonPath("$[0].lines[?(@.component == 'BASE_SALARY')]").isNotEmpty())
                .andExpect(jsonPath("$[0].lines[?(@.component == 'OVERTIME')]").isNotEmpty())
                .andExpect(jsonPath("$[0].lines[?(@.component == 'UNPAID_LEAVE')]").isNotEmpty())
                .andExpect(jsonPath("$[0].lines[?(@.component == 'SOCIAL_SECURITY')]").isNotEmpty())
                .andExpect(jsonPath("$[0].lines[?(@.component == 'INCOME_TAX')]").isNotEmpty());

        mockMvc.perform(authed(post("/api/v1/payroll/pay-runs/{id}/approve", payRunId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.approvedBy").value("admin"));

        // Approved runs are immutable.
        mockMvc.perform(authed(post("/api/v1/payroll/pay-runs/{id}/calculate", payRunId)))
                .andExpect(status().isConflict());

        mockMvc.perform(authed(post("/api/v1/payroll/pay-runs/{id}/mark-paid", payRunId)))
                .andExpect(jsonPath("$.status").value("PAID"));
        mockMvc.perform(authed(post("/api/v1/payroll/pay-runs/{id}/close", payRunId)))
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void duplicatePayRunForPeriodIsRejected() throws Exception {
        openPayRun("2026-04-01", "2026-04-30", "2.00");

        mockMvc.perform(authed(post("/api/v1/payroll/pay-runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"periodStart": "2026-04-01", "periodEnd": "2026-04-30"}
                                """)))
                .andExpect(status().isConflict());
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

    private void setCompensation(UUID employeeId, String salary, String effectiveFrom)
            throws Exception {
        mockMvc.perform(authed(post("/api/v1/payroll/compensations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeId": "%s", "baseSalary": %s, "currency": "MMK",
                                 "effectiveFrom": "%s"}
                                """.formatted(employeeId, salary, effectiveFrom))))
                .andExpect(status().isCreated());
    }

    private void addTaxBracket(String effectiveFrom, String lower, String upper, String rate)
            throws Exception {
        mockMvc.perform(authed(post("/api/v1/payroll/tax-brackets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"effectiveFrom": "%s", "lowerBound": %s, "upperBound": %s, "rate": %s}
                                """.formatted(effectiveFrom, lower,
                                upper == null ? "null" : upper, rate))))
                .andExpect(status().isCreated());
    }

    private void setSocialSecurity(String effectiveFrom, String employeeRate,
                                   String employerRate, String ceiling) throws Exception {
        mockMvc.perform(authed(post("/api/v1/payroll/social-security-rates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"effectiveFrom": "%s", "employeeRate": %s, "employerRate": %s,
                                 "wageCeiling": %s}
                                """.formatted(effectiveFrom, employeeRate, employerRate, ceiling))))
                .andExpect(status().isCreated());
    }

    private UUID openPayRun(String start, String end, String multiplier) throws Exception {
        return postForId("/api/v1/payroll/pay-runs", """
                {"periodStart": "%s", "periodEnd": "%s", "overtimeMultiplier": %s}
                """.formatted(start, end, multiplier));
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
