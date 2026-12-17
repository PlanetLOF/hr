package com.acme.hr.employees.integration;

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

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full-stack test against a real PostgreSQL database (Flyway migrations included).
 * Requires a reachable database; see {@code application-test.yml}.
 * Authenticates with the development HTTP Basic user {@code admin/admin}.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EmployeeApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void managesEmployeeLifecycle() throws Exception {
        UUID orgUnitId = createOrgUnit("ENG");
        UUID positionId = createPosition("SE", orgUnitId);
        UUID employeeId = hireEmployee(orgUnitId, positionId, "E001", "aung.kyaw@example.com");

        mockMvc.perform(authed(get("/api/v1/employees/{id}", employeeId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.assignments.length()").value(1));

        mockMvc.perform(authed(post("/api/v1/employees/{id}/contracts", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "PERMANENT", "startDate": "2026-01-05", "weeklyHours": 40}
                                """)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contracts.length()").value(1));

        mockMvc.perform(authed(post("/api/v1/employees/{id}/assignments", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orgUnitId": "%s", "positionId": "%s", "validFrom": "2026-06-01"}
                                """.formatted(orgUnitId, positionId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignments.length()").value(2))
                .andExpect(jsonPath("$.assignments[0].validTo").value("2026-05-31"))
                .andExpect(jsonPath("$.assignments[1].validTo").doesNotExist());

        mockMvc.perform(authed(post("/api/v1/employees/{id}/terminate", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"terminationDate": "2026-12-31"}
                                """)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("TERMINATED"))
                .andExpect(jsonPath("$.terminationDate").value("2026-12-31"));

        mockMvc.perform(authed(get("/api/v1/employees").param("status", "TERMINATED")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void duplicateEmployeeNumberIsRejected() throws Exception {
        UUID orgUnitId = createOrgUnit("OPS");
        UUID positionId = createPosition("OP", orgUnitId);
        hireEmployee(orgUnitId, positionId, "E100", "first@example.com");

        mockMvc.perform(authed(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(hireJson(orgUnitId, positionId, "E100", "second@example.com"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Business Rule Violation"));
    }

    @Test
    void employeeRoleCannotHire() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/employees")
                        .with(httpBasic("employee", "employee"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(hireJson(UUID.randomUUID(), UUID.randomUUID(), "E200", "x@example.com")))
                .andExpect(status().isForbidden())
                .andReturn();

        org.assertj.core.api.Assertions.assertThat(
                result.getResponse().getContentAsString()).doesNotContain("E200");
    }

    private UUID createOrgUnit(String code) throws Exception {
        return postForId("/api/v1/org-units", """
                {"code": "%s", "name": "%s unit"}
                """.formatted(code, code));
    }

    private UUID createPosition(String code, UUID orgUnitId) throws Exception {
        return postForId("/api/v1/positions", """
                {"code": "%s", "title": "%s", "orgUnitId": "%s"}
                """.formatted(code, code, orgUnitId));
    }

    private UUID hireEmployee(UUID orgUnitId, UUID positionId, String number, String email)
            throws Exception {
        return postForId("/api/v1/employees", hireJson(orgUnitId, positionId, number, email));
    }

    private static String hireJson(UUID orgUnitId, UUID positionId, String number, String email) {
        return """
                {
                  "employeeNumber": "%s",
                  "firstName": "Aung",
                  "lastName": "Kyaw",
                  "email": "%s",
                  "hireDate": "2026-01-05",
                  "orgUnitId": "%s",
                  "positionId": "%s"
                }
                """.formatted(number, email, orgUnitId, positionId);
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
