package com.acme.hr.employees.persistence;

import com.acme.hr.employees.domain.OrgUnit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrgUnitRepository extends JpaRepository<OrgUnit, UUID> {

    boolean existsByCode(String code);

    List<OrgUnit> findAllByOrderByCode();
}
