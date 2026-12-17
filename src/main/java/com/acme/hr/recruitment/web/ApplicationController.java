package com.acme.hr.recruitment.web;

import com.acme.hr.recruitment.domain.ApplicationStage;
import com.acme.hr.recruitment.internal.ApplicationService;
import com.acme.hr.recruitment.internal.OfferService;
import com.acme.hr.shared.web.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recruitment")
@Validated
public class ApplicationController {

    private final ApplicationService applications;
    private final OfferService offers;

    public ApplicationController(ApplicationService applications, OfferService offers) {
        this.applications = applications;
        this.offers = offers;
    }

    @PostMapping("/applications")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.ApplicationView apply(
            @Valid @RequestBody RecruitmentRequests.Apply request) {
        return RecruitmentViews.ApplicationView.from(
                applications.apply(request.candidateId(), request.requisitionId()));
    }

    @GetMapping("/applications")
    public PageResponse<RecruitmentViews.ApplicationView> list(
            @RequestParam(required = false) UUID requisitionId,
            @RequestParam(required = false) ApplicationStage stage,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(applications.list(requisitionId, stage, page, size)
                .map(RecruitmentViews.ApplicationView::from));
    }

    @GetMapping("/applications/{id}")
    public RecruitmentViews.ApplicationView get(@PathVariable UUID id) {
        return RecruitmentViews.ApplicationView.from(applications.get(id));
    }

    @PostMapping("/applications/{id}/transition")
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.ApplicationView transition(@PathVariable UUID id,
                                                       @Valid @RequestBody RecruitmentRequests.Transition request) {
        return RecruitmentViews.ApplicationView.from(
                applications.transition(id, request.targetStage()));
    }

    @PostMapping("/applications/{id}/interviews")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.InterviewView scheduleInterview(
            @PathVariable UUID id,
            @Valid @RequestBody RecruitmentRequests.ScheduleInterview request) {
        return RecruitmentViews.InterviewView.from(applications.scheduleInterview(id,
                request.scheduledAt(), request.interviewer(), request.mode(), request.notes()));
    }

    @GetMapping("/applications/{id}/interviews")
    public List<RecruitmentViews.InterviewView> interviews(@PathVariable UUID id) {
        return applications.interviews(id).stream()
                .map(RecruitmentViews.InterviewView::from).toList();
    }

    @PostMapping("/applications/{id}/offers")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.OfferView createOffer(
            @PathVariable UUID id,
            @Valid @RequestBody RecruitmentRequests.CreateOffer request) {
        return RecruitmentViews.OfferView.from(offers.create(id, request.salary(),
                request.currency(), request.startDate()));
    }

    @GetMapping("/applications/{id}/offer")
    public RecruitmentViews.OfferView offer(@PathVariable UUID id) {
        return RecruitmentViews.OfferView.from(offers.byApplication(id));
    }

    @PostMapping("/offers/{id}/accept")
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.OfferView acceptOffer(@PathVariable UUID id) {
        return RecruitmentViews.OfferView.from(offers.accept(id));
    }

    @PostMapping("/offers/{id}/decline")
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.OfferView declineOffer(@PathVariable UUID id) {
        return RecruitmentViews.OfferView.from(offers.decline(id));
    }
}
