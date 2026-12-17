package com.acme.hr.employees.persistence;

import com.acme.hr.employees.domain.Location;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LocationRepository extends JpaRepository<Location, UUID> {

    boolean existsByCode(String code);

    List<Location> findAllByOrderByCode();
}
