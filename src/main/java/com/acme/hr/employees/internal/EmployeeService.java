package com.acme.hr.employees.internal;

import com.acme.hr.employees.api.EmployeeApi;
import com.acme.hr.employees.api.EmployeeStatus;
import com.acme.hr.employees.api.EmployeeView;
import com.acme.hr.employees.api.AssignmentChanged;
import com.acme.hr.employees.api.EmployeeHired;
import com.acme.hr.employees.api.EmployeeTerminated;
import com.acme.hr.employees.domain.Assignment;
import com.acme.hr.employees.domain.Employee;
import com.acme.hr.employees.domain.EmploymentContract;
import com.acme.hr.employees.domain.OrgUnit;
import com.acme.hr.employees.domain.Position;
import com.acme.hr.employees.persistence.EmployeeRepository;
import com.acme.hr.employees.persistence.OrgUnitRepository;
import com.acme.hr.employees.persistence.PositionRepository;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import com.acme.hr.shared.id.EmployeeId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Application service for employee lifecycle operations.
 */
@Service
@Transactional
public class EmployeeService implements EmployeeApi {

    private final EmployeeRepository employees;
    private final OrgUnitRepository orgUnits;
    private final PositionRepository positions;
    private final ApplicationEventPublisher events;

    public EmployeeService(EmployeeRepository employees,
                           OrgUnitRepository orgUnits,
                           PositionRepository positions,
                           ApplicationEventPublisher events) {
        this.employees = employees;
        this.orgUnits = orgUnits;
        this.positions = positions;
        this.events = events;
    }

    public EmployeeView hire(EmployeeCommands.Hire command) {
        if (employees.existsByEmployeeNumber(command.employeeNumber())) {
            throw new BusinessRuleException(
                    "Employee number %s already exists".formatted(command.employeeNumber()));
        }
        if (employees.existsByEmailIgnoreCase(command.email())) {
            throw new BusinessRuleException("Email %s is already in use".formatted(command.email()));
        }
        requireOrgUnit(command.orgUnitId());
        Position position = requirePosition(command.positionId());
        requirePositionBelongsToOrgUnit(position, command.orgUnitId());
        if (command.managerId() != null) {
            requireEmployee(command.managerId());
        }

        Employee employee = Employee.hire(command.employeeNumber(), command.firstName(),
                command.lastName(), command.email(), command.hireDate());
        employee.assignTo(command.orgUnitId(), command.positionId(), command.managerId(), command.hireDate());
        employees.save(employee);

        events.publishEvent(new EmployeeHired(EmployeeId.of(employee.getId()),
                employee.getEmployeeNumber(), employee.getHireDate(), Instant.now()));
        return toView(employee);
    }

    public EmployeeView updatePersonalData(UUID employeeId, EmployeeCommands.UpdatePersonalData command) {
        Employee employee = requireEmployee(employeeId);
        if (employees.existsByEmailIgnoreCaseAndIdNot(command.email(), employeeId)) {
            throw new BusinessRuleException("Email %s is already in use".formatted(command.email()));
        }
        employee.updatePersonalData(command.firstName(), command.lastName(), command.email());
        return toView(employee);
    }

    public EmployeeView addContract(UUID employeeId, EmployeeCommands.AddContract command) {
        Employee employee = requireEmployee(employeeId);
        employee.addContract(command.type(), command.startDate(), command.endDate(), command.weeklyHours());
        return toView(employee);
    }

    public EmployeeView assign(UUID employeeId, EmployeeCommands.Assign command) {
        Employee employee = requireEmployee(employeeId);
        requireOrgUnit(command.orgUnitId());
        Position position = requirePosition(command.positionId());
        requirePositionBelongsToOrgUnit(position, command.orgUnitId());
        if (command.managerId() != null) {
            requireEmployee(command.managerId());
            if (command.managerId().equals(employeeId)) {
                throw new BusinessRuleException("An employee cannot be their own manager");
            }
        }
        Assignment assignment = employee.assignTo(command.orgUnitId(), command.positionId(),
                command.managerId(), command.validFrom());

        events.publishEvent(new AssignmentChanged(EmployeeId.of(employeeId),
                assignment.getOrgUnitId(), assignment.getPositionId(), assignment.getManagerId(),
                assignment.getValidFrom(), Instant.now()));
        return toView(employee);
    }

    public EmployeeView terminate(UUID employeeId, EmployeeCommands.Terminate command) {
        Employee employee = requireEmployee(employeeId);
        employee.terminate(command.terminationDate());

        events.publishEvent(new EmployeeTerminated(EmployeeId.of(employeeId),
                employee.getTerminationDate(), Instant.now()));
        return toView(employee);
    }

    @Transactional(readOnly = true)
    public EmployeeView get(UUID employeeId) {
        return toView(requireEmployee(employeeId));
    }

    @Transactional(readOnly = true)
    public Page<EmployeeView> list(EmployeeStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("employeeNumber"));
        Page<Employee> result = status == null
                ? employees.findAll(pageable)
                : employees.findByStatus(status, pageable);
        return result.map(EmployeeService::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EmployeeView> findById(EmployeeId id) {
        return employees.findById(id.value()).map(EmployeeService::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EmployeeView> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return employees.findByEmailIgnoreCase(email.trim()).map(EmployeeService::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UUID> findEmployeeIdByEmail(String email) {
        return findByEmail(email).map(view -> view.id().value());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActiveEmployee(EmployeeId id) {
        return employees.findById(id.value()).map(Employee::isActive).orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeId> listActiveEmployeeIds() {
        return employees.findByStatusOrderByEmployeeNumber(EmployeeStatus.ACTIVE).stream()
                .map(employee -> EmployeeId.of(employee.getId()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean orgUnitExists(UUID orgUnitId) {
        return orgUnits.existsById(orgUnitId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean positionExists(UUID positionId) {
        return positions.existsById(positionId);
    }

    private Employee requireEmployee(UUID employeeId) {
        return employees.findById(employeeId)
                .orElseThrow(() -> NotFoundException.of("Employee", employeeId));
    }

    private OrgUnit requireOrgUnit(UUID orgUnitId) {
        return orgUnits.findById(orgUnitId)
                .orElseThrow(() -> NotFoundException.of("Org unit", orgUnitId));
    }

    private Position requirePosition(UUID positionId) {
        return positions.findById(positionId)
                .orElseThrow(() -> NotFoundException.of("Position", positionId));
    }

    private static void requirePositionBelongsToOrgUnit(Position position, UUID orgUnitId) {
        if (position.getOrgUnitId() != null && !position.getOrgUnitId().equals(orgUnitId)) {
            throw new BusinessRuleException("Position %s does not belong to org unit %s"
                    .formatted(position.getId(), orgUnitId));
        }
    }

    private static EmployeeView toView(Employee employee) {
        return new EmployeeView(
                EmployeeId.of(employee.getId()),
                employee.getEmployeeNumber(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getStatus(),
                employee.getHireDate(),
                employee.getTerminationDate(),
                employee.getContracts().stream()
                        .map(EmployeeService::toView)
                        .toList(),
                employee.getAssignments().stream()
                        .map(EmployeeService::toView)
                        .toList());
    }

    private static EmployeeView.ContractView toView(EmploymentContract contract) {
        return new EmployeeView.ContractView(contract.getId(), contract.getType(),
                contract.getStartDate(), contract.getEndDate(), contract.getWeeklyHours());
    }

    private static EmployeeView.AssignmentView toView(Assignment assignment) {
        return new EmployeeView.AssignmentView(assignment.getId(), assignment.getOrgUnitId(),
                assignment.getPositionId(), assignment.getManagerId(),
                assignment.getValidFrom(), assignment.getValidTo());
    }
}
