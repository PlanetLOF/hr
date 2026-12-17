package com.acme.hr.recruitment.domain;

import com.acme.hr.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "offer", schema = "recruitment")
public class Offer extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "application_id", nullable = false, unique = true)
    private UUID applicationId;

    @Column(name = "salary", nullable = false, precision = 14, scale = 2)
    private BigDecimal salary;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OfferStatus status;

    @Column(name = "offered_at", nullable = false)
    private Instant offeredAt;

    @Column(name = "responded_at")
    private Instant respondedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected Offer() {
    }

    public static Offer make(UUID applicationId, BigDecimal salary, String currency,
                             LocalDate startDate, Instant now) {
        Objects.requireNonNull(applicationId, "applicationId");
        Objects.requireNonNull(salary, "salary");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(startDate, "startDate");
        if (salary.signum() < 0) {
            throw new IllegalArgumentException("salary must not be negative");
        }
        Offer offer = new Offer();
        offer.id = UUID.randomUUID();
        offer.applicationId = applicationId;
        offer.salary = salary;
        offer.currency = currency;
        offer.startDate = startDate;
        offer.status = OfferStatus.PENDING;
        offer.offeredAt = now;
        return offer;
    }

    public void accept(Instant at) {
        requirePending();
        this.status = OfferStatus.ACCEPTED;
        this.respondedAt = at;
    }

    public void decline(Instant at) {
        requirePending();
        this.status = OfferStatus.DECLINED;
        this.respondedAt = at;
    }

    private void requirePending() {
        if (status != OfferStatus.PENDING) {
            throw new IllegalStateException("Offer %s is already %s".formatted(id, status));
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getApplicationId() {
        return applicationId;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public String getCurrency() {
        return currency;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public OfferStatus getStatus() {
        return status;
    }

    public Instant getOfferedAt() {
        return offeredAt;
    }

    public Instant getRespondedAt() {
        return respondedAt;
    }
}
