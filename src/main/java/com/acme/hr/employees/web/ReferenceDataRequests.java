package com.acme.hr.employees.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * HTTP request payloads for reference data.
 */
public final class ReferenceDataRequests {

    private ReferenceDataRequests() {
    }

    public record CreateOrgUnit(
            @NotBlank @Size(max = 32) String code,
            @NotBlank @Size(max = 255) String name,
            UUID parentId) {
    }

    public record CreatePosition(
            @NotBlank @Size(max = 32) String code,
            @NotBlank @Size(max = 255) String title,
            UUID orgUnitId) {
    }

    public record CreateLocation(
            @NotBlank @Size(max = 32) String code,
            @NotBlank @Size(max = 255) String name,
            @NotBlank @Size(max = 64) String timeZone) {
    }
}
