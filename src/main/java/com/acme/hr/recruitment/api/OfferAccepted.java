package com.acme.hr.recruitment.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Published when a candidate accepts an offer.
 */
public record OfferAccepted(
        UUID offerId,
        UUID applicationId,
        UUID candidateId,
        UUID requisitionId,
        BigDecimal salary,
        String currency,
        LocalDate startDate,
        Instant occurredAt) {
}
