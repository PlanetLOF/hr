package com.acme.hr.reporting.persistence;

import com.acme.hr.reporting.domain.PayrollCost;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PayrollCostRepository extends JpaRepository<PayrollCost, UUID> {

    Optional<PayrollCost> findByPayRunId(UUID payRunId);

    List<PayrollCost> findAllByOrderByPeriodStartDesc();
}
