package com.acme.hr.shared.id;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

/**
 * Opaque cross-module reference to an employee. Modules never share
 * the Employees entity itself, only this identifier.
 */
public record EmployeeId(@JsonValue UUID value) {

    public EmployeeId {
        Objects.requireNonNull(value, "value");
    }

    public static EmployeeId of(UUID value) {
        return new EmployeeId(value);
    }

    public static EmployeeId random() {
        return new EmployeeId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
