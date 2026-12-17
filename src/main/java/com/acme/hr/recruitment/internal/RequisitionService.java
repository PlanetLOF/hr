package com.acme.hr.recruitment.internal;

import com.acme.hr.employees.api.EmployeeApi;
import com.acme.hr.recruitment.domain.JobPosting;
import com.acme.hr.recruitment.domain.Requisition;
import com.acme.hr.recruitment.domain.RequisitionStatus;
import com.acme.hr.recruitment.persistence.JobPostingRepository;
import com.acme.hr.recruitment.persistence.RequisitionRepository;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Requisitions (approved headcount) and their public postings.
 */
@Service
@Transactional
public class RequisitionService {

    private final RequisitionRepository requisitions;
    private final JobPostingRepository postings;
    private final EmployeeApi employees;

    public RequisitionService(RequisitionRepository requisitions, JobPostingRepository postings,
                              EmployeeApi employees) {
        this.requisitions = requisitions;
        this.postings = postings;
        this.employees = employees;
    }

    public Requisition create(String title, UUID orgUnitId, UUID positionId, int openings,
                              String description) {
        if (orgUnitId != null && !employees.orgUnitExists(orgUnitId)) {
            throw NotFoundException.of("Org unit", orgUnitId);
        }
        if (positionId != null && !employees.positionExists(positionId)) {
            throw NotFoundException.of("Position", positionId);
        }
        return requisitions.save(new Requisition(title, orgUnitId, positionId, openings, description));
    }

    public Requisition open(UUID requisitionId) {
        Requisition requisition = require(requisitionId);
        requisition.open();
        return requisition;
    }

    public Requisition hold(UUID requisitionId) {
        Requisition requisition = require(requisitionId);
        requisition.hold();
        return requisition;
    }

    public Requisition close(UUID requisitionId) {
        Requisition requisition = require(requisitionId);
        requisition.close();
        return requisition;
    }

    @Transactional(readOnly = true)
    public Requisition get(UUID requisitionId) {
        return require(requisitionId);
    }

    @Transactional(readOnly = true)
    public List<Requisition> list(RequisitionStatus status) {
        return status == null
                ? requisitions.findAllByOrderByCreatedAtDesc()
                : requisitions.findByStatusOrderByCreatedAtDesc(status);
    }

    public JobPosting createPosting(UUID requisitionId, String title, String description,
                                    UUID locationId) {
        Requisition requisition = require(requisitionId);
        if (!requisition.isOpen()) {
            throw new BusinessRuleException("Requisitions must be open before posting");
        }
        return postings.save(new JobPosting(requisitionId, title, description, locationId));
    }

    public JobPosting publishPosting(UUID postingId) {
        JobPosting posting = requirePosting(postingId);
        posting.publish(Instant.now());
        return posting;
    }

    public JobPosting closePosting(UUID postingId) {
        JobPosting posting = requirePosting(postingId);
        posting.close(Instant.now());
        return posting;
    }

    @Transactional(readOnly = true)
    public List<JobPosting> postings(UUID requisitionId) {
        return postings.findByRequisitionIdOrderByCreatedAtDesc(requisitionId);
    }

    private Requisition require(UUID requisitionId) {
        return requisitions.findById(requisitionId)
                .orElseThrow(() -> NotFoundException.of("Requisition", requisitionId));
    }

    private JobPosting requirePosting(UUID postingId) {
        return postings.findById(postingId)
                .orElseThrow(() -> NotFoundException.of("Job posting", postingId));
    }
}
