package com.acme.hr.attendance.internal;

import com.acme.hr.attendance.domain.Holiday;
import com.acme.hr.attendance.persistence.HolidayRepository;
import com.acme.hr.shared.error.BusinessRuleException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Public holiday calendar. In Myanmar the dates of Thingyan,
 * Thadingyut and Tazaungdaing follow the Myanmar calendar, so they are
 * always entered as data, never computed.
 */
@Service
@Transactional
public class HolidayService {

    private final HolidayRepository holidays;

    public HolidayService(HolidayRepository holidays) {
        this.holidays = holidays;
    }

    public Holiday create(LocalDate holidayDate, String name, UUID locationId) {
        if (holidays.countOn(holidayDate, locationId) > 0) {
            throw new BusinessRuleException("A holiday already exists on " + holidayDate);
        }
        return holidays.save(new Holiday(holidayDate, name, locationId));
    }

    @Transactional(readOnly = true)
    public List<Holiday> inYear(int year) {
        return holidays.findByHolidayDateBetweenOrderByHolidayDate(
                LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
    }

    @Transactional(readOnly = true)
    public Set<LocalDate> datesBetween(LocalDate from, LocalDate to) {
        return holidays.findByHolidayDateBetweenOrderByHolidayDate(from, to).stream()
                .map(Holiday::getHolidayDate)
                .collect(Collectors.toSet());
    }
}
