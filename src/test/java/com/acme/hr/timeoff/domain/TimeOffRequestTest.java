package com.acme.hr.timeoff.domain;

import com.acme.hr.timeoff.api.TimeOffRequestStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimeOffRequestTest {

    private static final UUID EMPLOYEE_ID = UUID.randomUUID();
    private static final UUID LEAVE_TYPE_ID = UUID.randomUUID();
    private static final LocalDate START = LocalDate.of(2026, 3, 2);
    private static final Instant NOW = Instant.parse("2026-02-01T00:00:00Z");

    private static TimeOffRequest submitted() {
        return TimeOffRequest.submit(EMPLOYEE_ID, LEAVE_TYPE_ID, START, START.plusDays(4),
                BigDecimal.valueOf(5), "Family trip", NOW);
    }

    @Test
    void submitStartsInSubmittedState() {
        TimeOffRequest request = submitted();

        assertThat(request.getStatus()).isEqualTo(TimeOffRequestStatus.SUBMITTED);
        assertThat(request.getRequestedAt()).isEqualTo(NOW);
        assertThat(request.getDecidedBy()).isNull();
    }

    @Test
    void submitRejectsInvertedPeriod() {
        assertThatThrownBy(() -> TimeOffRequest.submit(EMPLOYEE_ID, LEAVE_TYPE_ID,
                START, START.minusDays(1), BigDecimal.ONE, null, NOW))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void submitRejectsNonPositiveDays() {
        assertThatThrownBy(() -> TimeOffRequest.submit(EMPLOYEE_ID, LEAVE_TYPE_ID,
                START, START, BigDecimal.ZERO, null, NOW))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void approveMovesToApprovedAndRecordsDecider() {
        TimeOffRequest request = submitted();

        request.approve("manager", NOW.plusSeconds(60));

        assertThat(request.getStatus()).isEqualTo(TimeOffRequestStatus.APPROVED);
        assertThat(request.getDecidedBy()).isEqualTo("manager");
        assertThat(request.getDecidedAt()).isEqualTo(NOW.plusSeconds(60));
    }

    @Test
    void approvingTwiceFails() {
        TimeOffRequest request = submitted();
        request.approve("manager", NOW);

        assertThatThrownBy(() -> request.approve("manager", NOW))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cancellingApprovedRequestSignalsLedgerReversal() {
        TimeOffRequest request = submitted();
        request.approve("manager", NOW);

        boolean wasApproved = request.cancel("employee", NOW.plusSeconds(120));

        assertThat(wasApproved).isTrue();
        assertThat(request.getStatus()).isEqualTo(TimeOffRequestStatus.CANCELLED);
    }

    @Test
    void cancellingSubmittedRequestNeedsNoReversal() {
        boolean wasApproved = submitted().cancel("employee", NOW);

        assertThat(wasApproved).isFalse();
    }

    @Test
    void cancellingRejectedRequestFails() {
        TimeOffRequest request = submitted();
        request.reject("manager", NOW);

        assertThatThrownBy(() -> request.cancel("employee", NOW))
                .isInstanceOf(IllegalStateException.class);
    }
}
