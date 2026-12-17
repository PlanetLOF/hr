package com.acme.hr.recruitment.persistence;

import com.acme.hr.recruitment.domain.Requisition;
import com.acme.hr.recruitment.domain.RequisitionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RequisitionRepository extends JpaRepository<Requisition, UUID> {

    List<Requisition> findAllByOrderByCreatedAtDesc();

    List<Requisition> findByStatusOrderByCreatedAtDesc(RequisitionStatus status);
}
