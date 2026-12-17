package com.acme.hr.recruitment.web;

import com.acme.hr.recruitment.domain.ApplicationStage;
import com.acme.hr.recruitment.domain.InterviewMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * HTTP request payloads for the Recruitment module.
 */
public final class RecruitmentRequests {

    private RecruitmentRequests() {
    }

    public record CreateRequisition(
            @NotBlank @Size(max = 255) String title,
            UUID orgUnitId,
            UUID positionId,
            @Min(1) int openings,
            @Size(max = 2000) String description) {
    }

    public record CreatePosting(
            @NotNull UUID requisitionId,
            @NotBlank @Size(max = 255) String title,
            @Size(max = 4000) String description,
            UUID locationId) {
    }

    public record RegisterCandidate(
            @NotBlank @Size(max = 100) String firstName,
            @NotBlank @Size(max = 100) String lastName,
            @NotBlank @Email @Size(max = 255) String email,
            @Size(max = 50) String phone) {
    }

    public record Apply(
            @NotNull UUID candidateId,
            @NotNull UUID requisitionId) {
    }

    public record Transition(@NotNull ApplicationStage targetStage) {
    }

    public record ScheduleInterview(
            @NotNull Instant scheduledAt,
            @NotBlank @Size(max = 255) String interviewer,
            @NotNull InterviewMode mode,
            @Size(max = 1000) String notes) {
    }

    public record CreateOffer(
            @NotNull @DecimalMin("0") BigDecimal salary,
            @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
            @NotNull LocalDate startDate) {
    }
}
