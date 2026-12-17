package com.acme.hr.timeoff.persistence;

import com.acme.hr.timeoff.domain.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, UUID> {

    boolean existsByCode(String code);

    List<LeaveType> findAllByOrderByCode();

    List<LeaveType> findByActiveTrueOrderByCode();
}
