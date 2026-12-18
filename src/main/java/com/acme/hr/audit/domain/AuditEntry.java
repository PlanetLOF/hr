package com.acme.hr.audit.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Append-only record of one mutating API call. Never updated or deleted.
 */
@Entity
@Table(name = "audit_entry", schema = "audit")
public class AuditEntry {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    @Column(name = "actor", length = 255, updatable = false)
    private String actor;

    @Column(name = "http_method", nullable = false, length = 10, updatable = false)
    private String httpMethod;

    @Column(name = "path", nullable = false, length = 500, updatable = false)
    private String path;

    @Column(name = "status", nullable = false, updatable = false)
    private int status;

    protected AuditEntry() {
    }

    public AuditEntry(String actor, String httpMethod, String path, int status) {
        this.id = UUID.randomUUID();
        this.occurredAt = Instant.now();
        this.actor = actor;
        this.httpMethod = Objects.requireNonNull(httpMethod, "httpMethod");
        this.path = Objects.requireNonNull(path, "path");
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getActor() {
        return actor;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public String getPath() {
        return path;
    }

    public int getStatus() {
        return status;
    }
}
