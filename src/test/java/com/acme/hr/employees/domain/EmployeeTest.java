package com.acme.hr.employees.domain;

import com.acme.hr.employees.api.ContractType;
import com.acme.hr.employees.api.EmployeeStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmployeeTest {

    private static final LocalDate HIRE_DATE = LocalDate.of(2026, 1, 5);

    private static Employee employee() {
        return Employee.hire("E001", "Aung", "Kyaw", "aung.kyaw@example.com", HIRE_DATE);
    }

    @Test
    void hireCreatesActiveEmployee() {
        Employee employee = employee();

        assertThat(employee.getStatus()).isEqualTo(EmployeeStatus.ACTIVE);
        assertThat(employee.getHireDate()).isEqualTo(HIRE_DATE);
        assertThat(employee.getTerminationDate()).isNull();
        assertThat(employee.getAssignments()).isEmpty();
        assertThat(employee.getContracts()).isEmpty();
    }

    @Test
    void emailIsNormalized() {
        Employee employee = Employee.hire("E002", "Aung", "Kyaw", "  Aung.Kyaw@Example.COM ", HIRE_DATE);

        assertThat(employee.getEmail()).isEqualTo("aung.kyaw@example.com");
    }

    @Test
    void blankEmployeeNumberIsRejected() {
        assertThatThrownBy(() -> Employee.hire(" ", "Aung", "Kyaw", "a@example.com", HIRE_DATE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void terminationBeforeHireDateIsRejected() {
        Employee employee = employee();

        assertThatThrownBy(() -> employee.terminate(HIRE_DATE.minusDays(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void terminatingTwiceFails() {
        Employee employee = employee();
        employee.terminate(HIRE_DATE.plusYears(1));

        assertThatThrownBy(() -> employee.terminate(HIRE_DATE.plusYears(2)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void contractEndingBeforeStartIsRejected() {
        Employee employee = employee();

        assertThatThrownBy(() -> employee.addContract(
                ContractType.PERMANENT, HIRE_DATE, HIRE_DATE.minusDays(1), BigDecimal.valueOf(40)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void newAssignmentClosesPreviousOpenAssignment() {
        Employee employee = employee();
        UUID orgUnitId = UUID.randomUUID();
        LocalDate reassignment = HIRE_DATE.plusMonths(5);

        employee.assignTo(orgUnitId, null, null, HIRE_DATE);
        employee.assignTo(orgUnitId, null, null, reassignment);

        assertThat(employee.getAssignments()).hasSize(2);
        assertThat(employee.getAssignments().get(0).getValidTo()).isEqualTo(reassignment.minusDays(1));
        assertThat(employee.getAssignments().get(1).getValidTo()).isNull();
    }

    @Test
    void assignmentWithSameStartDateIsRejected() {
        Employee employee = employee();
        employee.assignTo(UUID.randomUUID(), null, null, HIRE_DATE);

        assertThatThrownBy(() -> employee.assignTo(UUID.randomUUID(), null, null, HIRE_DATE))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
