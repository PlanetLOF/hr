package com.acme.hr.employees.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.ZoneId;
import java.util.UUID;

@Entity
@Table(name = "location", schema = "employees")
public class Location extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 32)
    private String code;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "time_zone", nullable = false, length = 64)
    private String timeZone;

    protected Location() {
    }

    public Location(String code, String name, String timeZone) {
        this.id = UUID.randomUUID();
        this.code = requireText(code);
        this.name = requireText(name);
        this.timeZone = ZoneId.of(requireText(timeZone)).getId();
    }

    private static String requireText(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("value must not be blank");
        }
        return value.trim();
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public ZoneId zoneId() {
        return ZoneId.of(timeZone);
    }
}
