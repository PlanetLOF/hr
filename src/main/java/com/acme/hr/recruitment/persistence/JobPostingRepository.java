package com.acme.hr.recruitment.persistence;

import com.acme.hr.recruitment.domain.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JobPostingRepository extends JpaRepository<JobPosting, UUID> {

    List<JobPosting> findByRequisitionIdOrderByCreatedAtDesc(UUID requisitionId);
}
