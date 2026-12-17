package com.acme.hr.recruitment.internal;

import com.acme.hr.recruitment.api.CandidateHired;
import com.acme.hr.recruitment.api.OfferAccepted;
import com.acme.hr.recruitment.domain.Application;
import com.acme.hr.recruitment.domain.ApplicationStage;
import com.acme.hr.recruitment.domain.Offer;
import com.acme.hr.recruitment.domain.Requisition;
import com.acme.hr.recruitment.persistence.ApplicationRepository;
import com.acme.hr.recruitment.persistence.OfferRepository;
import com.acme.hr.recruitment.persistence.RequisitionRepository;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Offers: made from the INTERVIEW/OFFER stage, accepted (which hires the
 * candidate) or declined.
 */
@Service
@Transactional
public class OfferService {

    private final OfferRepository offers;
    private final ApplicationRepository applications;
    private final RequisitionRepository requisitions;
    private final ApplicationEventPublisher events;

    public OfferService(OfferRepository offers, ApplicationRepository applications,
                        RequisitionRepository requisitions, ApplicationEventPublisher events) {
        this.offers = offers;
        this.applications = applications;
        this.requisitions = requisitions;
        this.events = events;
    }

    public Offer create(UUID applicationId, BigDecimal salary, String currency,
                        LocalDate startDate) {
        Application application = requireApplication(applicationId);
        if (application.getStage() != ApplicationStage.INTERVIEW
                && application.getStage() != ApplicationStage.OFFER) {
            throw new BusinessRuleException(
                    "An offer can only be made from the INTERVIEW or OFFER stage");
        }
        if (offers.findByApplicationId(applicationId).isPresent()) {
            throw new BusinessRuleException("An offer for this application already exists");
        }
        Instant now = Instant.now();
        if (application.getStage() == ApplicationStage.INTERVIEW) {
            application.moveTo(ApplicationStage.OFFER, now);
        }
        return offers.save(Offer.make(applicationId, salary, currency, startDate, now));
    }

    public Offer accept(UUID offerId) {
        Offer offer = requireOffer(offerId);
        Instant now = Instant.now();
        offer.accept(now);

        Application application = requireApplication(offer.getApplicationId());
        application.moveTo(ApplicationStage.HIRED, now);
        Requisition requisition = requisitions.findById(application.getRequisitionId())
                .orElseThrow(() -> NotFoundException.of("Requisition",
                        application.getRequisitionId()));

        events.publishEvent(new OfferAccepted(offer.getId(), application.getId(),
                application.getCandidateId(), application.getRequisitionId(),
                offer.getSalary(), offer.getCurrency(), offer.getStartDate(), now));
        events.publishEvent(new CandidateHired(application.getId(), application.getCandidateId(),
                application.getRequisitionId(), requisition.getPositionId(),
                requisition.getOrgUnitId(), offer.getStartDate(), now));
        return offer;
    }

    public Offer decline(UUID offerId) {
        Offer offer = requireOffer(offerId);
        offer.decline(Instant.now());
        return offer;
    }

    @Transactional(readOnly = true)
    public Offer byApplication(UUID applicationId) {
        return offers.findByApplicationId(applicationId)
                .orElseThrow(() -> NotFoundException.of("Offer for application", applicationId));
    }

    private Application requireApplication(UUID applicationId) {
        return applications.findById(applicationId)
                .orElseThrow(() -> NotFoundException.of("Application", applicationId));
    }

    private Offer requireOffer(UUID offerId) {
        return offers.findById(offerId)
                .orElseThrow(() -> NotFoundException.of("Offer", offerId));
    }
}
