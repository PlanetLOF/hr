package com.acme.hr.attendance.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Public holiday, company-wide when {@code locationId} is null.
 */
@Entity
@Table(name = "holiday", schema = "attendance")
public class Holiday extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "holiday_date", nullable = false)
    private LocalDate holidayDate;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "location_id")
    private UUID locationId;

    protected Holiday() {
    }

    public Holiday(LocalDate holidayDate, String name, UUID locationId) {
        Objects.requireNonNull(holidayDate, "holidayDate");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        this.id = UUID.randomUUID();
        this.holidayDate = holidayDate;
        this.name = name.trim();
        this.locationId = locationId;
    }

    public UUID getId() {
        return id;
    }

    public LocalDate getHolidayDate() {
        return holidayDate;
    }

    public String getName() {
        return name;
    }

    public UUID getLocationId() {
        return locationId;
    }
}
