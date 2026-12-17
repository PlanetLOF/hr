package com.acme.hr.employees.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "org_unit", schema = "employees")
public class OrgUnit extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 32)
    private String code;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "parent_id")
    private UUID parentId;

    protected OrgUnit() {
    }

    public OrgUnit(String code, String name, UUID parentId) {
        this.id = UUID.randomUUID();
        this.code = requireText(code);
        this.name = requireText(name);
        this.parentId = parentId;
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

    public UUID getParentId() {
        return parentId;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof OrgUnit orgUnit && Objects.equals(id, orgUnit.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
