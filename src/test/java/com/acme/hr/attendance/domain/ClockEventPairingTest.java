package com.acme.hr.attendance.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClockEventPairingTest {

    private static final UUID EMPLOYEE_ID = UUID.randomUUID();
    private static final Instant DAY_ONE_9AM = Instant.parse("2026-03-02T02:30:00Z");

    private static ClockEvent event(ClockEventType type, Instant at) {
        return new ClockEvent(EMPLOYEE_ID, type, at, "WEB", null);
    }

    @Test
    void pairsClockInAndOut() {
        int minutes = ClockEventPairing.workedMinutes(List.of(
                event(ClockEventType.CLOCK_IN, DAY_ONE_9AM),
                event(ClockEventType.CLOCK_OUT, DAY_ONE_9AM.plusSeconds(8 * 3600))));

        assertThat(minutes).isEqualTo(480);
    }

    @Test
    void ignoresTrailingClockIn() {
        int minutes = ClockEventPairing.workedMinutes(List.of(
                event(ClockEventType.CLOCK_IN, DAY_ONE_9AM),
                event(ClockEventType.CLOCK_OUT, DAY_ONE_9AM.plusSeconds(3600)),
                event(ClockEventType.CLOCK_IN, DAY_ONE_9AM.plusSeconds(7200))));

        assertThat(minutes).isEqualTo(60);
    }

    @Test
    void ignoresClockOutWithoutClockIn() {
        int minutes = ClockEventPairing.workedMinutes(List.of(
                event(ClockEventType.CLOCK_OUT, DAY_ONE_9AM)));

        assertThat(minutes).isZero();
    }

    @Test
    void rejectsTwoClockInsInARow() {
        assertThatThrownBy(() -> ClockEventPairing.workedMinutes(List.of(
                event(ClockEventType.CLOCK_IN, DAY_ONE_9AM),
                event(ClockEventType.CLOCK_IN, DAY_ONE_9AM.plusSeconds(3600)))))
                .isInstanceOf(IllegalStateException.class);
    }
}
