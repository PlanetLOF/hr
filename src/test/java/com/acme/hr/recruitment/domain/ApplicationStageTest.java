package com.acme.hr.recruitment.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationStageTest {

    @Test
    void followsTheHiringPipeline() {
        assertThat(ApplicationStage.APPLIED.canTransitionTo(ApplicationStage.SCREENING)).isTrue();
        assertThat(ApplicationStage.SCREENING.canTransitionTo(ApplicationStage.INTERVIEW)).isTrue();
        assertThat(ApplicationStage.INTERVIEW.canTransitionTo(ApplicationStage.OFFER)).isTrue();
        assertThat(ApplicationStage.OFFER.canTransitionTo(ApplicationStage.HIRED)).isTrue();
    }

    @Test
    void cannotSkipStages() {
        assertThat(ApplicationStage.APPLIED.canTransitionTo(ApplicationStage.OFFER)).isFalse();
        assertThat(ApplicationStage.SCREENING.canTransitionTo(ApplicationStage.HIRED)).isFalse();
    }

    @Test
    void canRejectOrWithdrawFromAnyNonTerminalStage() {
        assertThat(ApplicationStage.APPLIED.canTransitionTo(ApplicationStage.REJECTED)).isTrue();
        assertThat(ApplicationStage.INTERVIEW.canTransitionTo(ApplicationStage.WITHDRAWN)).isTrue();
        assertThat(ApplicationStage.OFFER.canTransitionTo(ApplicationStage.REJECTED)).isTrue();
    }

    @Test
    void terminalStagesCannotTransition() {
        assertThat(ApplicationStage.HIRED.isTerminal()).isTrue();
        assertThat(ApplicationStage.REJECTED.isTerminal()).isTrue();
        assertThat(ApplicationStage.WITHDRAWN.isTerminal()).isTrue();
        assertThat(ApplicationStage.HIRED.canTransitionTo(ApplicationStage.OFFER)).isFalse();
    }

    @Test
    void cannotTransitionToTheSameStage() {
        assertThat(ApplicationStage.INTERVIEW.canTransitionTo(ApplicationStage.INTERVIEW)).isFalse();
    }
}
