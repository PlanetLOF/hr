package com.acme.hr.shared.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Resolves the current authenticated principal to an Employee and enforces
 * self-or-privileged access for employee-scoped resources.
 *
 * <p>Resolution is by principal name (email/username) matched against the
 * employee email via {@link EmployeeDirectory}. This keeps the security
 * component in the shared module while Employees provides the lookup.
 * It works for both HTTP Basic (username) and OIDC JWT (subject/email) as
 * long as the principal name equals the employee email.
 */
@Component("employeeAccess")
public class CurrentEmployeeAccess {

    private final EmployeeDirectory employees;

    public CurrentEmployeeAccess(EmployeeDirectory employees) {
        this.employees = employees;
    }

    /** @return true if the caller may read data of any employee. */
    public boolean isPrivileged(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && hasAnyRole(authentication, Roles.HR_ADMIN, Roles.MANAGER, Roles.PAYROLL_ADMIN);
    }

    /** @return true if the caller is HR admin/manager/payroll admin or the owner of employeeId. */
    public boolean canAccessEmployee(UUID employeeId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (isPrivileged(authentication)) {
            return true;
        }
        return currentEmployeeId(authentication)
                .map(id -> id.equals(employeeId))
                .orElse(false);
    }

    /** Requires that the caller may access the given employee's resources. */
    public void requireAccess(UUID employeeId, Authentication authentication) {
        if (!canAccessEmployee(employeeId, authentication)) {
            throw new AccessDeniedException("Not allowed to access resources for employee " + employeeId);
        }
    }

    public Optional<UUID> currentEmployeeId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return Optional.empty();
        }
        return employees.findEmployeeIdByEmail(authentication.getName());
    }

    /** @return the caller's employee id, or throws if the principal is not linked to an employee. */
    public UUID requireCurrentEmployee(Authentication authentication) {
        return currentEmployeeId(authentication)
                .orElseThrow(() -> new AccessDeniedException(
                        "The authenticated user is not linked to an employee record"));
    }

    /**
     * Resolves the employee for the given notification recipient and checks access.
     * Used by notification read where we only know the notification id.
     */
    public boolean canAccessRecipient(UUID recipientEmployeeId, Authentication authentication) {
        return canAccessEmployee(recipientEmployeeId, authentication);
    }

    public void requireRecipientAccess(UUID recipientEmployeeId, Authentication authentication) {
        if (!canAccessRecipient(recipientEmployeeId, authentication)) {
            throw new AccessDeniedException("Not allowed to access this notification");
        }
    }

    private static boolean hasAnyRole(Authentication authentication, String... roles) {
        for (String role : roles) {
            String authority = "ROLE_" + role;
            if (authentication.getAuthorities().stream()
                    .anyMatch(a -> authority.equals(a.getAuthority()))) {
                return true;
            }
        }
        return false;
    }
}
