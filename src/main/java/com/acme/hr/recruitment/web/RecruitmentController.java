package com.acme.hr.recruitment.web;

import com.acme.hr.recruitment.domain.RequisitionStatus;
import com.acme.hr.recruitment.internal.CandidateService;
import com.acme.hr.recruitment.internal.RequisitionService;
import jakarta.validation.Valid;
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
public class RecruitmentController {

    private final RequisitionService requisitions;
    private final CandidateService candidates;

    public RecruitmentController(RequisitionService requisitions, CandidateService candidates) {
        this.requisitions = requisitions;
        this.candidates = candidates;
    }

    @PostMapping("/requisitions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.RequisitionView createRequisition(
            @Valid @RequestBody RecruitmentRequests.CreateRequisition request) {
        return RecruitmentViews.RequisitionView.from(requisitions.create(request.title(),
                request.orgUnitId(), request.positionId(), request.openings(),
                request.description()));
    }

    @GetMapping("/requisitions")
    public List<RecruitmentViews.RequisitionView> requisitions(
            @RequestParam(required = false) RequisitionStatus status) {
        return requisitions.list(status).stream()
                .map(RecruitmentViews.RequisitionView::from).toList();
    }

    @GetMapping("/requisitions/{id}")
    public RecruitmentViews.RequisitionView requisition(@PathVariable UUID id) {
        return RecruitmentViews.RequisitionView.from(requisitions.get(id));
    }

    @PostMapping("/requisitions/{id}/open")
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.RequisitionView open(@PathVariable UUID id) {
        return RecruitmentViews.RequisitionView.from(requisitions.open(id));
    }

    @PostMapping("/requisitions/{id}/hold")
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.RequisitionView hold(@PathVariable UUID id) {
        return RecruitmentViews.RequisitionView.from(requisitions.hold(id));
    }

    @PostMapping("/requisitions/{id}/close")
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.RequisitionView close(@PathVariable UUID id) {
        return RecruitmentViews.RequisitionView.from(requisitions.close(id));
    }

    @PostMapping("/postings")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.PostingView createPosting(
            @Valid @RequestBody RecruitmentRequests.CreatePosting request) {
        return RecruitmentViews.PostingView.from(requisitions.createPosting(
                request.requisitionId(), request.title(), request.description(),
                request.locationId()));
    }

    @GetMapping("/postings")
    public List<RecruitmentViews.PostingView> postings(@RequestParam UUID requisitionId) {
        return requisitions.postings(requisitionId).stream()
                .map(RecruitmentViews.PostingView::from).toList();
    }

    @PostMapping("/postings/{id}/publish")
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.PostingView publish(@PathVariable UUID id) {
        return RecruitmentViews.PostingView.from(requisitions.publishPosting(id));
    }

    @PostMapping("/postings/{id}/close")
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.PostingView closePosting(@PathVariable UUID id) {
        return RecruitmentViews.PostingView.from(requisitions.closePosting(id));
    }

    @PostMapping("/candidates")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECRUITER', 'HR_ADMIN')")
    public RecruitmentViews.CandidateView registerCandidate(
            @Valid @RequestBody RecruitmentRequests.RegisterCandidate request) {
        return RecruitmentViews.CandidateView.from(candidates.register(request.firstName(),
                request.lastName(), request.email(), request.phone()));
    }

    @GetMapping("/candidates")
    public List<RecruitmentViews.CandidateView> candidates() {
        return candidates.all().stream().map(RecruitmentViews.CandidateView::from).toList();
    }

    @GetMapping("/candidates/{id}")
    public RecruitmentViews.CandidateView candidate(@PathVariable UUID id) {
        return RecruitmentViews.CandidateView.from(candidates.get(id));
    }
}
