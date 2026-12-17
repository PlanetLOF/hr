package com.acme.hr.attendance.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Pairs clock events into worked intervals. A trailing clock-in
 * (still working) is ignored.
 */
public final class ClockEventPairing {

    private ClockEventPairing() {
    }

    public static int workedMinutes(List<ClockEvent> events) {
        long totalMinutes = 0;
        Instant clockedIn = null;
        for (ClockEvent event : events) {
            if (event.getEventType() == ClockEventType.CLOCK_IN) {
                if (clockedIn != null) {
                    throw new IllegalStateException("Two clock-ins in a row");
                }
                clockedIn = event.getOccurredAt();
            } else if (clockedIn != null) {
                totalMinutes += Duration.between(clockedIn, event.getOccurredAt()).toMinutes();
                clockedIn = null;
            }
        }
        return Math.toIntExact(totalMinutes);
    }
}
