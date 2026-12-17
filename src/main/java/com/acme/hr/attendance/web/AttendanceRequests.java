package com.acme.hr.attendance.web;

import com.acme.hr.attendance.domain.ClockEventType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * HTTP request payloads for the Attendance module.
 */
public final class AttendanceRequests {

    private AttendanceRequests() {
    }

    public record CreateHoliday(
            @NotNull LocalDate holidayDate,
            @NotBlank @Size(max = 255) String name,
            UUID locationId) {
    }

    public record RecordClockEvent(
            @NotNull UUID employeeId,
            @NotNull ClockEventType eventType,
            @NotNull Instant occurredAt,
            @Size(max = 500) String note) {
    }

    public record SetSchedule(
            @NotNull UUID employeeId,
            @Min(1) @Max(1440) int dailyMinutes,
            @NotNull LocalDate effectiveFrom) {
    }

    public record GenerateTimesheet(
            @NotNull UUID employeeId,
            @NotNull LocalDate periodStart,
            @NotNull LocalDate periodEnd) {
    }
}
