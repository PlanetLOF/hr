package com.acme.hr.recruitment.web;

import com.acme.hr.recruitment.domain.Application;
import com.acme.hr.recruitment.domain.ApplicationStage;
import com.acme.hr.recruitment.domain.Candidate;
import com.acme.hr.recruitment.domain.Interview;
import com.acme.hr.recruitment.domain.InterviewMode;
import com.acme.hr.recruitment.domain.JobPosting;
import com.acme.hr.recruitment.domain.Offer;
import com.acme.hr.recruitment.domain.OfferStatus;
import com.acme.hr.recruitment.domain.Requisition;
import com.acme.hr.recruitment.domain.RequisitionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * HTTP response payloads for the Recruitment module.
 */
public final class RecruitmentViews {

    private RecruitmentViews() {
    }

    public record RequisitionView(UUID id, String title, UUID orgUnitId, UUID positionId,
                                  int openings, RequisitionStatus status, String description) {

        public static RequisitionView from(Requisition requisition) {
            return new RequisitionView(requisition.getId(), requisition.getTitle(),
                    requisition.getOrgUnitId(), requisition.getPositionId(),
                    requisition.getOpenings(), requisition.getStatus(),
                    requisition.getDescription());
        }
    }

    public record PostingView(UUID id, UUID requisitionId, String title, String description,
                              UUID locationId, Instant publishedAt, Instant closedAt) {

        public static PostingView from(JobPosting posting) {
            return new PostingView(posting.getId(), posting.getRequisitionId(),
                    posting.getTitle(), posting.getDescription(), posting.getLocationId(),
                    posting.getPublishedAt(), posting.getClosedAt());
        }
    }

    public record CandidateView(UUID id, String firstName, String lastName, String email,
                                String phone) {

        public static CandidateView from(Candidate candidate) {
            return new CandidateView(candidate.getId(), candidate.getFirstName(),
                    candidate.getLastName(), candidate.getEmail(), candidate.getPhone());
        }
    }

    public record ApplicationView(UUID id, UUID candidateId, UUID requisitionId,
                                  ApplicationStage stage, Instant appliedAt,
                                  Instant stageChangedAt) {

        public static ApplicationView from(Application application) {
            return new ApplicationView(application.getId(), application.getCandidateId(),
                    application.getRequisitionId(), application.getStage(),
                    application.getAppliedAt(), application.getStageChangedAt());
        }
    }

    public record InterviewView(UUID id, UUID applicationId, Instant scheduledAt,
                                String interviewer, InterviewMode mode, String notes) {

        public static InterviewView from(Interview interview) {
            return new InterviewView(interview.getId(), interview.getApplicationId(),
                    interview.getScheduledAt(), interview.getInterviewer(), interview.getMode(),
                    interview.getNotes());
        }
    }

    public record OfferView(UUID id, UUID applicationId, BigDecimal salary, String currency,
                            LocalDate startDate, OfferStatus status, Instant offeredAt,
                            Instant respondedAt) {

        public static OfferView from(Offer offer) {
            return new OfferView(offer.getId(), offer.getApplicationId(), offer.getSalary(),
                    offer.getCurrency(), offer.getStartDate(), offer.getStatus(),
                    offer.getOfferedAt(), offer.getRespondedAt());
        }
    }
}
