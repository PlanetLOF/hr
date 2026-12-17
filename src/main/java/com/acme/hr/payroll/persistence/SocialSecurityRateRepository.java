package com.acme.hr.payroll.persistence;

import com.acme.hr.payroll.domain.SocialSecurityRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface SocialSecurityRateRepository extends JpaRepository<SocialSecurityRate, UUID> {

    boolean existsByEffectiveFrom(LocalDate effectiveFrom);

    Optional<SocialSecurityRate> findFirstByEffectiveFromLessThanEqualOrderByEffectiveFromDesc(
            LocalDate date);
}
