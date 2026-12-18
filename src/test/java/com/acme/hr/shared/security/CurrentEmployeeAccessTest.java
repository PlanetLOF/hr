package com.acme.hr.shared.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CurrentEmployeeAccessTest {

    private final UUID employeeId = UUID.randomUUID();
    private final UUID otherEmployeeId = UUID.randomUUID();

    @Test
    void hrAdminCanAccessAnyEmployee() {
        CurrentEmployeeAccess access = new CurrentEmployeeAccess(email -> Optional.empty());
        var auth = auth("admin", "ROLE_HR_ADMIN");

        assertThat(access.canAccessEmployee(employeeId, auth)).isTrue();
        access.requireAccess(employeeId, auth); // no throw
    }

    @Test
    void managerCanAccessAnyEmployee() {
        CurrentEmployeeAccess access = new CurrentEmployeeAccess(email -> Optional.empty());
        var auth = auth("manager", "ROLE_MANAGER");

        assertThat(access.canAccessEmployee(employeeId, auth)).isTrue();
    }

    @Test
    void employeeCanAccessOnlySelf() {
        CurrentEmployeeAccess access = new CurrentEmployeeAccess(email -> Optional.of(employeeId));
        var auth = auth("aung@example.com", "ROLE_EMPLOYEE");

        assertThat(access.canAccessEmployee(employeeId, auth)).isTrue();
        assertThat(access.canAccessEmployee(otherEmployeeId, auth)).isFalse();
        assertThatThrownBy(() -> access.requireAccess(otherEmployeeId, auth))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void unknownPrincipalCannotAccessOtherEmployee() {
        CurrentEmployeeAccess access = new CurrentEmployeeAccess(email -> Optional.empty());
        var auth = auth("nobody@example.com", "ROLE_EMPLOYEE");

        assertThat(access.canAccessEmployee(employeeId, auth)).isFalse();
        assertThatThrownBy(() -> access.requireAccess(employeeId, auth))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void privilegedRolesAreRecognized() {
        CurrentEmployeeAccess access = new CurrentEmployeeAccess(email -> Optional.empty());

        assertThat(access.isPrivileged(auth("admin", "ROLE_HR_ADMIN"))).isTrue();
        assertThat(access.isPrivileged(auth("manager", "ROLE_MANAGER"))).isTrue();
        assertThat(access.isPrivileged(auth("payroll", "ROLE_PAYROLL_ADMIN"))).isTrue();
        assertThat(access.isPrivileged(auth("employee", "ROLE_EMPLOYEE"))).isFalse();
    }

    @Test
    void requireCurrentEmployeeFailsWhenPrincipalIsUnlinked() {
        CurrentEmployeeAccess access = new CurrentEmployeeAccess(email -> Optional.empty());

        assertThatThrownBy(() -> access.requireCurrentEmployee(auth("nobody@example.com", "ROLE_EMPLOYEE")))
                .isInstanceOf(AccessDeniedException.class);
    }

    private static TestingAuthenticationToken auth(String name, String... authorities) {
        return new TestingAuthenticationToken(name, "n/a",
                List.of(authorities).stream().map(SimpleGrantedAuthority::new).toList());
    }
}
