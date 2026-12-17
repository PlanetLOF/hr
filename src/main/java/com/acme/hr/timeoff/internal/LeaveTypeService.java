package com.acme.hr.timeoff.internal;

import com.acme.hr.timeoff.domain.LeaveType;
import com.acme.hr.timeoff.persistence.LeaveTypeRepository;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Maintains the configurable leave categories.
 */
@Service
@Transactional
public class LeaveTypeService {

    private final LeaveTypeRepository leaveTypes;

    public LeaveTypeService(LeaveTypeRepository leaveTypes) {
        this.leaveTypes = leaveTypes;
    }

    public LeaveType create(String code, String name, boolean paid, BigDecimal annualEntitlementDays) {
        if (leaveTypes.existsByCode(code)) {
            throw new BusinessRuleException("Leave type code %s already exists".formatted(code));
        }
        return leaveTypes.save(new LeaveType(code, name, paid, annualEntitlementDays));
    }

    @Transactional(readOnly = true)
    public List<LeaveType> all() {
        return leaveTypes.findAllByOrderByCode();
    }

    public LeaveType deactivate(UUID id) {
        LeaveType leaveType = leaveTypes.findById(id)
                .orElseThrow(() -> NotFoundException.of("Leave type", id));
        leaveType.deactivate();
        return leaveType;
    }
}
