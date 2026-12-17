package com.acme.hr.employees.web;

import com.acme.hr.employees.api.EmployeeStatus;
import com.acme.hr.employees.api.EmployeeView;
import com.acme.hr.employees.internal.EmployeeService;
import com.acme.hr.shared.id.EmployeeId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller/HTTP concerns only. Authorization is covered by
 * {@code EmployeeApiIntegrationTest} against the real security setup.
 */
@WebMvcTest(EmployeeController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerTest {

    private static final UUID ORG_UNIT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID POSITION_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    private static final String HIRE_JSON = """
            {
              "employeeNumber": "E001",
              "firstName": "Aung",
              "lastName": "Kyaw",
              "email": "aung.kyaw@example.com",
              "hireDate": "2026-01-05",
              "orgUnitId": "%s",
              "positionId": "%s"
            }
            """.formatted(ORG_UNIT_ID, POSITION_ID);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    void hireReturns201() throws Exception {
        given(employeeService.hire(any())).willReturn(new EmployeeView(
                EmployeeId.random(), "E001", "Aung", "Kyaw", "aung.kyaw@example.com",
                EmployeeStatus.ACTIVE, LocalDate.of(2026, 1, 5), null, List.of(), List.of()));

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(HIRE_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeNumber").value("E001"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void hireReturns400WithFieldErrorsForInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeNumber": "", "firstName": "", "lastName": "",
                                 "email": "not-an-email", "hireDate": null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors.employeeNumber").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void hireReturns404ForUnknownOrgUnit() throws Exception {
        given(employeeService.hire(any()))
                .willThrow(com.acme.hr.shared.error.NotFoundException.of("Org unit", ORG_UNIT_ID));

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(HIRE_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"));
    }
}
