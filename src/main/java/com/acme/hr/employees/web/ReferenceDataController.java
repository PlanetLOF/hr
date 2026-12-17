package com.acme.hr.employees.web;

import com.acme.hr.employees.internal.ReferenceDataService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ReferenceDataController {

    private final ReferenceDataService referenceData;

    public ReferenceDataController(ReferenceDataService referenceData) {
        this.referenceData = referenceData;
    }

    @PostMapping("/org-units")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('HR_ADMIN')")
    public ReferenceDataViews.OrgUnitView createOrgUnit(
            @Valid @RequestBody ReferenceDataRequests.CreateOrgUnit request) {
        return ReferenceDataViews.OrgUnitView.from(
                referenceData.createOrgUnit(request.code(), request.name(), request.parentId()));
    }

    @GetMapping("/org-units")
    public List<ReferenceDataViews.OrgUnitView> orgUnits() {
        return referenceData.orgUnits().stream().map(ReferenceDataViews.OrgUnitView::from).toList();
    }

    @PostMapping("/positions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('HR_ADMIN')")
    public ReferenceDataViews.PositionView createPosition(
            @Valid @RequestBody ReferenceDataRequests.CreatePosition request) {
        return ReferenceDataViews.PositionView.from(
                referenceData.createPosition(request.code(), request.title(), request.orgUnitId()));
    }

    @GetMapping("/positions")
    public List<ReferenceDataViews.PositionView> positions() {
        return referenceData.positions().stream().map(ReferenceDataViews.PositionView::from).toList();
    }

    @PostMapping("/locations")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('HR_ADMIN')")
    public ReferenceDataViews.LocationView createLocation(
            @Valid @RequestBody ReferenceDataRequests.CreateLocation request) {
        return ReferenceDataViews.LocationView.from(
                referenceData.createLocation(request.code(), request.name(), request.timeZone()));
    }

    @GetMapping("/locations")
    public List<ReferenceDataViews.LocationView> locations() {
        return referenceData.locations().stream().map(ReferenceDataViews.LocationView::from).toList();
    }
}
