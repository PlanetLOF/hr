package com.acme.hr.attendance.persistence;

import com.acme.hr.attendance.domain.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface HolidayRepository extends JpaRepository<Holiday, UUID> {

    List<Holiday> findByHolidayDateBetweenOrderByHolidayDate(LocalDate from, LocalDate to);

    @Query("""
            select count(h) from Holiday h
            where h.holidayDate = :date
              and (h.locationId = :locationId or (h.locationId is null and :locationId is null))
            """)
    long countOn(@Param("date") LocalDate date, @Param("locationId") UUID locationId);
}
