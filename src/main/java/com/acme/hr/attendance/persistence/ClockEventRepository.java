package com.acme.hr.attendance.persistence;

import com.acme.hr.attendance.domain.ClockEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClockEventRepository extends JpaRepository<ClockEvent, UUID> {

    Optional<ClockEvent> findFirstByEmployeeIdOrderByOccurredAtDesc(UUID employeeId);

    List<ClockEvent> findByEmployeeIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAt(
            UUID employeeId, Instant from, Instant to);

    List<ClockEvent> findByOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAt(
            Instant from, Instant to);
}
