package com.acme.hr.recruitment.persistence;

import com.acme.hr.recruitment.domain.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidateRepository extends JpaRepository<Candidate, UUID> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<Candidate> findByEmailIgnoreCase(String email);

    List<Candidate> findAllByOrderByLastNameAscFirstNameAsc();
}
