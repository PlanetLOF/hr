package com.acme.hr.payroll.web;

import com.acme.hr.payroll.internal.CompensationService;
import com.acme.hr.payroll.internal.StatutoryConfigService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll")
@Validated
public class PayrollConfigController {

    private final CompensationService compensations;
    private final StatutoryConfigService statutory;

    public PayrollConfigController(CompensationService compensations,
                                   StatutoryConfigService statutory) {
        this.compensations = compensations;
        this.statutory = statutory;
    }

    @PostMapping("/compensations")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'PAYROLL_ADMIN')")
    public PayrollViews.CompensationView setCompensation(
            @Valid @RequestBody PayrollRequests.SetCompensation request) {
        return PayrollViews.CompensationView.from(compensations.set(request.employeeId(),
                request.baseSalary(), request.currency(), request.effectiveFrom()));
    }

    @GetMapping("/compensations/{employeeId}")
    public List<PayrollViews.CompensationView> compensationHistory(@PathVariable UUID employeeId) {
        return compensations.history(employeeId).stream()
                .map(PayrollViews.CompensationView::from).toList();
    }

    @PostMapping("/tax-brackets")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('PAYROLL_ADMIN')")
    public PayrollViews.TaxBracketView addTaxBracket(
            @Valid @RequestBody PayrollRequests.AddTaxBracket request) {
        return PayrollViews.TaxBracketView.from(statutory.addTaxBracket(request.effectiveFrom(),
                request.lowerBound(), request.upperBound(), request.rate()));
    }

    @GetMapping("/tax-brackets")
    public List<PayrollViews.TaxBracketView> taxBrackets(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveFrom) {
        return statutory.taxBrackets(effectiveFrom).stream()
                .map(PayrollViews.TaxBracketView::from).toList();
    }

    @PostMapping("/social-security-rates")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('PAYROLL_ADMIN')")
    public PayrollViews.SocialSecurityRateView setSocialSecurityRate(
            @Valid @RequestBody PayrollRequests.SetSocialSecurityRate request) {
        return PayrollViews.SocialSecurityRateView.from(statutory.setSocialSecurityRate(
                request.effectiveFrom(), request.employeeRate(), request.employerRate(),
                request.wageCeiling()));
    }

    @GetMapping("/social-security-rates")
    public List<PayrollViews.SocialSecurityRateView> socialSecurityRates() {
        return statutory.socialSecurityRates().stream()
                .map(PayrollViews.SocialSecurityRateView::from).toList();
    }
}
