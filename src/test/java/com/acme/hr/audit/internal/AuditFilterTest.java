package com.acme.hr.audit.internal;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditFilterTest {

    @Mock AuditRecorder recorder;
    AuditFilter filter;

    @BeforeEach
    void setUp() {
        filter = new AuditFilter(recorder);
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void recordsMutatingApiCallWithActorAndStatus() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("admin", "n/a", "ROLE_HR_ADMIN"));
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/employees");
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(201);

        filter.doFilter(request, response, (req, res) -> { });

        verify(recorder).record("admin", "POST", "/api/v1/employees", 201);
    }

    @Test
    void recordsAnonymousActorForUnauthenticatedCalls() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/time-off/requests");
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(401);

        filter.doFilter(request, response, (req, res) -> { });

        verify(recorder).record("anonymous", "POST", "/api/v1/time-off/requests", 401);
    }

    @Test
    void recordsEvenWhenTheRequestFails() {
        MockHttpServletRequest request = new MockHttpServletRequest("PUT", "/api/v1/employees/1");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThatThrownBy(() -> filter.doFilter(request, response,
                (req, res) -> { throw new ServletException("boom"); }))
                .isInstanceOf(ServletException.class);

        verify(recorder).record("anonymous", "PUT", "/api/v1/employees/1", 200);
    }

    @Test
    void ignoresReadOnlyRequests() {
        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("GET", "/api/v1/employees"))).isTrue();
        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("POST", "/api/v1/employees"))).isFalse();
    }

    @Test
    void ignoresNonApiPaths() {
        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("POST", "/actuator/shutdown"))).isTrue();
    }

    @Test
    void auditingFailureDoesNotBreakTheRequest() throws Exception {
        org.mockito.Mockito.doThrow(new IllegalStateException("db down"))
                .when(recorder).record(org.mockito.ArgumentMatchers.any(),
                        org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                        org.mockito.ArgumentMatchers.anyInt());
        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", "/api/v1/employees/1");
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(204);

        filter.doFilter(request, response, (req, res) -> { });

        assertThat(response.getStatus()).isEqualTo(204);
        verify(recorder).record("anonymous", "DELETE", "/api/v1/employees/1", 204);
    }
}
