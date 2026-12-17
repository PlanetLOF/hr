package com.acme.hr.recruitment.persistence;

import com.acme.hr.recruitment.domain.Interview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InterviewRepository extends JpaRepository<Interview, UUID> {

    List<Interview> findByApplicationIdOrderByScheduledAt(UUID applicationId);
}
