package com.acme.hr.recruitment.api;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Published when an accepted candidate becomes a hire. Carries the
 * requisition's org unit and position so an employee can be created.
 */
public record CandidateHired(
        UUID applicationId,
        UUID candidateId,
        UUID requisitionId,
        UUID positionId,
        UUID orgUnitId,
        LocalDate startDate,
        Instant occurredAt) {
}
