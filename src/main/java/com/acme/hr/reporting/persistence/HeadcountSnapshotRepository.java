package com.acme.hr.reporting.persistence;

import com.acme.hr.reporting.domain.HeadcountSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HeadcountSnapshotRepository extends JpaRepository<HeadcountSnapshot, UUID> {

    Optional<HeadcountSnapshot> findByAsOfDate(LocalDate asOfDate);

    List<HeadcountSnapshot> findAllByOrderByAsOfDateDesc();
}
