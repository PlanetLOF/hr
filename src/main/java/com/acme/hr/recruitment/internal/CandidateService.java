package com.acme.hr.recruitment.internal;

import com.acme.hr.recruitment.domain.Candidate;
import com.acme.hr.recruitment.persistence.CandidateRepository;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CandidateService {

    private final CandidateRepository candidates;

    public CandidateService(CandidateRepository candidates) {
        this.candidates = candidates;
    }

    public Candidate register(String firstName, String lastName, String email, String phone) {
        if (candidates.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException("A candidate with email %s already exists".formatted(email));
        }
        return candidates.save(new Candidate(firstName, lastName, email, phone));
    }

    @Transactional(readOnly = true)
    public Candidate get(UUID candidateId) {
        return candidates.findById(candidateId)
                .orElseThrow(() -> NotFoundException.of("Candidate", candidateId));
    }

    @Transactional(readOnly = true)
    public List<Candidate> all() {
        return candidates.findAllByOrderByLastNameAscFirstNameAsc();
    }
}
