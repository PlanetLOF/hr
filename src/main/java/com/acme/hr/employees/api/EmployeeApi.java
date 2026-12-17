package com.acme.hr.employees.api;

import com.acme.hr.shared.id.EmployeeId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Public contract of the Employees module. Other modules may only
 * depend on this interface, the view types and the published events.
 */
public interface EmployeeApi {

    Optional<EmployeeView> findById(EmployeeId id);

    boolean isActiveEmployee(EmployeeId id);

    List<EmployeeId> listActiveEmployeeIds();

    boolean orgUnitExists(UUID orgUnitId);

    boolean positionExists(UUID positionId);
}
