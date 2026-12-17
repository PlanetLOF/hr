package com.acme.hr.employees.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "position", schema = "employees")
public class Position extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 32)
    private String code;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "org_unit_id")
    private UUID orgUnitId;

    protected Position() {
    }

    public Position(String code, String title, UUID orgUnitId) {
        this.id = UUID.randomUUID();
        this.code = requireText(code);
        this.title = requireText(title);
        this.orgUnitId = orgUnitId;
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

    public String getTitle() {
        return title;
    }

    public UUID getOrgUnitId() {
        return orgUnitId;
    }
}
