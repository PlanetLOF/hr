package com.acme.hr.recruitment.domain;

/**
 * Hiring pipeline. Terminal stages cannot transition further.
 */
public enum ApplicationStage {
    APPLIED,
    SCREENING,
    INTERVIEW,
    OFFER,
    HIRED,
    REJECTED,
    WITHDRAWN;

    public boolean isTerminal() {
        return this == HIRED || this == REJECTED || this == WITHDRAWN;
    }

    public boolean canTransitionTo(ApplicationStage target) {
        if (isTerminal() || target == this) {
            return false;
        }
        return switch (this) {
            case APPLIED -> target == SCREENING || target == REJECTED || target == WITHDRAWN;
            case SCREENING -> target == INTERVIEW || target == REJECTED || target == WITHDRAWN;
            case INTERVIEW -> target == OFFER || target == REJECTED || target == WITHDRAWN;
            case OFFER -> target == HIRED || target == REJECTED || target == WITHDRAWN;
            default -> false;
        };
    }
}
