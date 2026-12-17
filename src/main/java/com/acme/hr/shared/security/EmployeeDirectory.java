package com.acme.hr.shared.security;

import java.util.Optional;
import java.util.UUID;

/**
 * Port used by security to resolve an authenticated principal to an employee.
 * Implemented by the Employees module.
 */
public interface EmployeeDirectory {

    Optional<UUID> findEmployeeIdByEmail(String email);
}
