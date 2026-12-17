package com.acme.hr.employees.persistence;

import com.acme.hr.employees.domain.Position;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PositionRepository extends JpaRepository<Position, UUID> {

    boolean existsByCode(String code);

    List<Position> findAllByOrderByCode();
}
