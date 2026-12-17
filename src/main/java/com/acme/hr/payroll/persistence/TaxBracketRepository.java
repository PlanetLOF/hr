package com.acme.hr.payroll.persistence;

import com.acme.hr.payroll.domain.TaxBracket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TaxBracketRepository extends JpaRepository<TaxBracket, UUID> {

    List<TaxBracket> findByEffectiveFromOrderByLowerBoundAsc(LocalDate effectiveFrom);

    List<TaxBracket> findByEffectiveFromLessThanEqualOrderByEffectiveFromDescLowerBoundAsc(LocalDate date);
}
