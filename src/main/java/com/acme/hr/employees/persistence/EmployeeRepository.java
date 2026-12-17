package com.acme.hr.employees.persistence;

import com.acme.hr.employees.api.EmployeeStatus;
import com.acme.hr.employees.domain.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    boolean existsByEmployeeNumber(String employeeNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);

    Optional<Employee> findByEmailIgnoreCase(String email);

    Page<Employee> findByStatus(EmployeeStatus status, Pageable pageable);

    List<Employee> findByStatusOrderByEmployeeNumber(EmployeeStatus status);
}
