package com.acme.hr.payroll.internal;

import com.acme.hr.payroll.domain.SocialSecurityRate;
import com.acme.hr.payroll.domain.TaxBracket;
import com.acme.hr.payroll.persistence.SocialSecurityRateRepository;
import com.acme.hr.payroll.persistence.TaxBracketRepository;
import com.acme.hr.shared.error.BusinessRuleException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Effective-dated statutory tables (annual Union Tax Law schedules,
 * social security rates). Figures are entered per tax year after
 * verification - none are hardcoded.
 */
@Service
@Transactional
public class StatutoryConfigService {

    private final TaxBracketRepository taxBrackets;
    private final SocialSecurityRateRepository socialSecurityRates;

    public StatutoryConfigService(TaxBracketRepository taxBrackets,
                                  SocialSecurityRateRepository socialSecurityRates) {
        this.taxBrackets = taxBrackets;
        this.socialSecurityRates = socialSecurityRates;
    }

    public TaxBracket addTaxBracket(LocalDate effectiveFrom, BigDecimal lowerBound,
                                    BigDecimal upperBound, BigDecimal rate) {
        TaxBracket candidate = new TaxBracket(effectiveFrom, lowerBound, upperBound, rate);
        for (TaxBracket existing : taxBrackets.findByEffectiveFromOrderByLowerBoundAsc(effectiveFrom)) {
            if (overlaps(candidate, existing)) {
                throw new BusinessRuleException(
                        "Tax bracket overlaps existing bracket starting at %s"
                                .formatted(existing.getLowerBound()));
            }
        }
        return taxBrackets.save(candidate);
    }

    public SocialSecurityRate setSocialSecurityRate(LocalDate effectiveFrom,
                                                    BigDecimal employeeRate,
                                                    BigDecimal employerRate,
                                                    BigDecimal wageCeiling) {
        if (socialSecurityRates.existsByEffectiveFrom(effectiveFrom)) {
            throw new BusinessRuleException(
                    "A social security rate for %s already exists".formatted(effectiveFrom));
        }
        return socialSecurityRates.save(new SocialSecurityRate(
                effectiveFrom, employeeRate, employerRate, wageCeiling));
    }

    @Transactional(readOnly = true)
    public List<TaxBracket> taxBrackets(LocalDate effectiveFrom) {
        return taxBrackets.findByEffectiveFromOrderByLowerBoundAsc(effectiveFrom);
    }

    /**
     * The latest bracket schedule effective at the given date.
     */
    @Transactional(readOnly = true)
    public List<TaxBracket> taxBracketsFor(LocalDate date) {
        List<TaxBracket> all =
                taxBrackets.findByEffectiveFromLessThanEqualOrderByEffectiveFromDescLowerBoundAsc(date);
        if (all.isEmpty()) {
            return List.of();
        }
        LocalDate latest = all.getFirst().getEffectiveFrom();
        return all.stream().filter(bracket -> bracket.getEffectiveFrom().equals(latest)).toList();
    }

    @Transactional(readOnly = true)
    public List<SocialSecurityRate> socialSecurityRates() {
        return socialSecurityRates.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<SocialSecurityRate> socialSecurityRateFor(LocalDate date) {
        return socialSecurityRates.findFirstByEffectiveFromLessThanEqualOrderByEffectiveFromDesc(date);
    }

    private static boolean overlaps(TaxBracket a, TaxBracket b) {
        boolean aStartsBelowBEnds = b.getUpperBound() == null
                || a.getLowerBound().compareTo(b.getUpperBound()) < 0;
        boolean bStartsBelowAEnds = a.getUpperBound() == null
                || b.getLowerBound().compareTo(a.getUpperBound()) < 0;
        return aStartsBelowBEnds && bStartsBelowAEnds;
    }
}
