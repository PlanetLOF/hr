package com.acme.hr.recruitment.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApplicationTest {

    private static final Instant NOW = Instant.parse("2026-03-01T00:00:00Z");

    @Test
    void startsInAppliedStage() {
        Application application = Application.apply(UUID.randomUUID(), UUID.randomUUID(), NOW);

        assertThat(application.getStage()).isEqualTo(ApplicationStage.APPLIED);
        assertThat(application.getAppliedAt()).isEqualTo(NOW);
    }

    @Test
    void movesThroughThePipeline() {
        Application application = Application.apply(UUID.randomUUID(), UUID.randomUUID(), NOW);

        application.moveTo(ApplicationStage.SCREENING, NOW.plusSeconds(60));

        assertThat(application.getStage()).isEqualTo(ApplicationStage.SCREENING);
        assertThat(application.getStageChangedAt()).isEqualTo(NOW.plusSeconds(60));
    }

    @Test
    void rejectsInvalidTransition() {
        Application application = Application.apply(UUID.randomUUID(), UUID.randomUUID(), NOW);

        assertThatThrownBy(() -> application.moveTo(ApplicationStage.OFFER, NOW))
                .isInstanceOf(IllegalStateException.class);
    }
}
