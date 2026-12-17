package com.acme.hr.recruitment.internal;

import com.acme.hr.recruitment.domain.Application;
import com.acme.hr.recruitment.domain.ApplicationStage;
import com.acme.hr.recruitment.domain.Interview;
import com.acme.hr.recruitment.domain.InterviewMode;
import com.acme.hr.recruitment.domain.Requisition;
import com.acme.hr.recruitment.persistence.ApplicationRepository;
import com.acme.hr.recruitment.persistence.CandidateRepository;
import com.acme.hr.recruitment.persistence.InterviewRepository;
import com.acme.hr.recruitment.persistence.RequisitionRepository;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Applications through the hiring pipeline, plus interview scheduling.
 */
@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applications;
    private final RequisitionRepository requisitions;
    private final CandidateRepository candidates;
    private final InterviewRepository interviews;

    public ApplicationService(ApplicationRepository applications, RequisitionRepository requisitions,
                              CandidateRepository candidates, InterviewRepository interviews) {
        this.applications = applications;
        this.requisitions = requisitions;
        this.candidates = candidates;
        this.interviews = interviews;
    }

    public Application apply(UUID candidateId, UUID requisitionId) {
        Requisition requisition = requisitions.findById(requisitionId)
                .orElseThrow(() -> NotFoundException.of("Requisition", requisitionId));
        candidates.findById(candidateId)
                .orElseThrow(() -> NotFoundException.of("Candidate", candidateId));
        if (!requisition.isOpen()) {
            throw new BusinessRuleException("Requisitions must be open to accept applications");
        }
        if (applications.existsByCandidateIdAndRequisitionId(candidateId, requisitionId)) {
            throw new BusinessRuleException(
                    "The candidate has already applied to this requisition");
        }
        return applications.save(Application.apply(candidateId, requisitionId, Instant.now()));
    }

    public Application transition(UUID applicationId, ApplicationStage targetStage) {
        Application application = require(applicationId);
        application.moveTo(targetStage, Instant.now());
        return application;
    }

    public Interview scheduleInterview(UUID applicationId, Instant scheduledAt,
                                       String interviewer, InterviewMode mode, String notes) {
        Application application = require(applicationId);
        if (application.getStage() != ApplicationStage.INTERVIEW) {
            throw new BusinessRuleException(
                    "Interviews can only be scheduled while the application is in INTERVIEW");
        }
        return interviews.save(new Interview(applicationId, scheduledAt, interviewer, mode, notes));
    }

    @Transactional(readOnly = true)
    public List<Interview> interviews(UUID applicationId) {
        require(applicationId);
        return interviews.findByApplicationIdOrderByScheduledAt(applicationId);
    }

    @Transactional(readOnly = true)
    public Application get(UUID applicationId) {
        return require(applicationId);
    }

    @Transactional(readOnly = true)
    public Page<Application> list(UUID requisitionId, ApplicationStage stage, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "appliedAt"));
        if (requisitionId != null && stage != null) {
            return applications.findByRequisitionIdAndStage(requisitionId, stage, pageable);
        }
        if (requisitionId != null) {
            return applications.findByRequisitionId(requisitionId, pageable);
        }
        if (stage != null) {
            return applications.findByStage(stage, pageable);
        }
        return applications.findAll(pageable);
    }

    private Application require(UUID applicationId) {
        return applications.findById(applicationId)
                .orElseThrow(() -> NotFoundException.of("Application", applicationId));
    }
}
