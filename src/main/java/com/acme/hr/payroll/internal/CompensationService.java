package com.acme.hr.payroll.internal;

import com.acme.hr.employees.api.EmployeeApi;
import com.acme.hr.payroll.domain.Compensation;
import com.acme.hr.payroll.persistence.CompensationRepository;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import com.acme.hr.shared.id.EmployeeId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Effective-dated base salary per employee.
 */
@Service
@Transactional
public class CompensationService {

    private final CompensationRepository compensations;
    private final EmployeeApi employees;

    public CompensationService(CompensationRepository compensations, EmployeeApi employees) {
        this.compensations = compensations;
        this.employees = employees;
    }

    public Compensation set(UUID employeeId, BigDecimal baseSalary, String currency,
                             LocalDate effectiveFrom) {
        employees.findById(EmployeeId.of(employeeId))
                .orElseThrow(() -> NotFoundException.of("Employee", employeeId));
        if (!"MMK".equals(currency)) {
            throw new BusinessRuleException(
                    "Only MMK compensation is supported by the Myanmar payroll calculator");
        }
        compensations.findByEmployeeIdOrderByEffectiveFromDesc(employeeId).stream()
                .filter(compensation -> compensation.getEffectiveTo() == null)
                .findFirst()
                .ifPresent(open -> {
                    if (open.getEffectiveFrom().equals(effectiveFrom)) {
                        throw new BusinessRuleException(
                                "Compensation starting %s already exists".formatted(effectiveFrom));
                    }
                    if (open.getEffectiveFrom().isBefore(effectiveFrom)) {
                        open.close(effectiveFrom.minusDays(1));
                    }
                });
        return compensations.save(new Compensation(employeeId, baseSalary, currency, effectiveFrom));
    }

    @Transactional(readOnly = true)
    public List<Compensation> history(UUID employeeId) {
        return compensations.findByEmployeeIdOrderByEffectiveFromDesc(employeeId);
    }
}
