package com.acme.hr.employees.domain;

import com.acme.hr.employees.api.ContractType;
import com.acme.hr.employees.api.EmployeeStatus;
import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate root for an employed person, including their contracts
 * and organizational assignments.
 */
@Entity
@Table(name = "employee", schema = "employees")
public class Employee extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "employee_number", nullable = false, unique = true, length = 32)
    private String employeeNumber;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EmployeeStatus status;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "termination_date")
    private LocalDate terminationDate;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<EmploymentContract> contracts = new ArrayList<>();

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Assignment> assignments = new ArrayList<>();

    protected Employee() {
    }

    public static Employee hire(String employeeNumber, String firstName, String lastName,
                                String email, LocalDate hireDate) {
        Objects.requireNonNull(hireDate, "hireDate");
        Employee employee = new Employee();
        employee.id = UUID.randomUUID();
        employee.employeeNumber = requireText(employeeNumber, "employeeNumber");
        employee.firstName = requireText(firstName, "firstName");
        employee.lastName = requireText(lastName, "lastName");
        employee.email = normalizeEmail(email);
        employee.hireDate = hireDate;
        employee.status = EmployeeStatus.ACTIVE;
        return employee;
    }

    public void updatePersonalData(String firstName, String lastName, String email) {
        this.firstName = requireText(firstName, "firstName");
        this.lastName = requireText(lastName, "lastName");
        this.email = normalizeEmail(email);
    }

    public EmploymentContract addContract(ContractType type, LocalDate startDate,
                                          LocalDate endDate, BigDecimal weeklyHours) {
        EmploymentContract contract = new EmploymentContract(this, type, startDate, endDate, weeklyHours);
        contracts.add(contract);
        return contract;
    }

    /**
     * Adds a new effective-dated assignment and closes the previous open one
     * the day before the new assignment starts.
     */
    public Assignment assignTo(UUID orgUnitId, UUID positionId, UUID managerId, LocalDate validFrom) {
        Objects.requireNonNull(validFrom, "validFrom");
        boolean sameStartAlreadyOpen = assignments.stream()
                .anyMatch(assignment -> assignment.getValidTo() == null
                        && assignment.getValidFrom().equals(validFrom));
        if (sameStartAlreadyOpen) {
            throw new IllegalArgumentException(
                    "An open assignment starting %s already exists".formatted(validFrom));
        }
        assignments.stream()
                .filter(assignment -> assignment.getValidTo() == null)
                .filter(assignment -> assignment.getValidFrom().isBefore(validFrom))
                .forEach(assignment -> assignment.close(validFrom.minusDays(1)));
        Assignment assignment = new Assignment(this, orgUnitId, positionId, managerId, validFrom);
        assignments.add(assignment);
        return assignment;
    }

    public void terminate(LocalDate terminationDate) {
        Objects.requireNonNull(terminationDate, "terminationDate");
        if (status == EmployeeStatus.TERMINATED) {
            throw new IllegalStateException("Employee %s is already terminated".formatted(employeeNumber));
        }
        if (terminationDate.isBefore(hireDate)) {
            throw new IllegalArgumentException(
                    "Termination date %s is before hire date %s".formatted(terminationDate, hireDate));
        }
        this.terminationDate = terminationDate;
        this.status = EmployeeStatus.TERMINATED;
    }

    public boolean isActive() {
        return status == EmployeeStatus.ACTIVE;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    private static String normalizeEmail(String email) {
        String normalized = requireText(email, "email").toLowerCase(Locale.ROOT);
        if (!normalized.contains("@")) {
            throw new IllegalArgumentException("email must be a valid address");
        }
        return normalized;
    }

    public UUID getId() {
        return id;
    }

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public EmployeeStatus getStatus() {
        return status;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public LocalDate getTerminationDate() {
        return terminationDate;
    }

    public long getVersion() {
        return version;
    }

    public List<EmploymentContract> getContracts() {
        return List.copyOf(contracts);
    }

    public List<Assignment> getAssignments() {
        return List.copyOf(assignments);
    }
}
