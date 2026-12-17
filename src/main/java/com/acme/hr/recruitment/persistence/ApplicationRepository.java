package com.acme.hr.recruitment.persistence;

import com.acme.hr.recruitment.domain.Application;
import com.acme.hr.recruitment.domain.ApplicationStage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ApplicationRepository extends JpaRepository<Application, UUID> {

    boolean existsByCandidateIdAndRequisitionId(UUID candidateId, UUID requisitionId);

    Page<Application> findByRequisitionId(UUID requisitionId, Pageable pageable);

    Page<Application> findByStage(ApplicationStage stage, Pageable pageable);

    Page<Application> findByRequisitionIdAndStage(UUID requisitionId, ApplicationStage stage,
                                                  Pageable pageable);

    long countByRequisitionId(UUID requisitionId);
}
