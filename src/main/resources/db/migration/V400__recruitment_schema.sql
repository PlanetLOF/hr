-- Recruitment module schema (version block 400-499).

CREATE SCHEMA IF NOT EXISTS recruitment;

CREATE TABLE recruitment.requisition (
    id            UUID PRIMARY KEY,
    title         VARCHAR(255) NOT NULL,
    org_unit_id   UUID,
    position_id   UUID,
    openings      INTEGER      NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    description   VARCHAR(2000),
    version       BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_requisition_openings CHECK (openings > 0)
);

CREATE INDEX ix_requisition_status ON recruitment.requisition (status);

CREATE TABLE recruitment.job_posting (
    id             UUID PRIMARY KEY,
    requisition_id UUID         NOT NULL REFERENCES recruitment.requisition (id),
    title          VARCHAR(255) NOT NULL,
    description    VARCHAR(4000),
    location_id    UUID,
    published_at   TIMESTAMPTZ,
    closed_at      TIMESTAMPTZ,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX ix_posting_requisition ON recruitment.job_posting (requisition_id);

CREATE TABLE recruitment.candidate (
    id         UUID PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(255) NOT NULL,
    phone      VARCHAR(50),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_candidate_email_lower ON recruitment.candidate (lower(email));

CREATE TABLE recruitment.application (
    id              UUID PRIMARY KEY,
    candidate_id    UUID        NOT NULL REFERENCES recruitment.candidate (id),
    requisition_id  UUID        NOT NULL REFERENCES recruitment.requisition (id),
    stage           VARCHAR(20) NOT NULL,
    applied_at      TIMESTAMPTZ NOT NULL,
    stage_changed_at TIMESTAMPTZ,
    version         BIGINT      NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_application_candidate_requisition
    ON recruitment.application (candidate_id, requisition_id);
CREATE INDEX ix_application_requisition ON recruitment.application (requisition_id, stage);

CREATE TABLE recruitment.interview (
    id             UUID PRIMARY KEY,
    application_id UUID         NOT NULL REFERENCES recruitment.application (id) ON DELETE CASCADE,
    scheduled_at   TIMESTAMPTZ  NOT NULL,
    interviewer    VARCHAR(255) NOT NULL,
    mode           VARCHAR(20)  NOT NULL,
    notes          VARCHAR(1000),
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX ix_interview_application ON recruitment.interview (application_id, scheduled_at);

CREATE TABLE recruitment.offer (
    id             UUID PRIMARY KEY,
    application_id UUID           NOT NULL UNIQUE REFERENCES recruitment.application (id),
    salary         NUMERIC(14, 2) NOT NULL,
    currency       VARCHAR(3)     NOT NULL,
    start_date     DATE           NOT NULL,
    status         VARCHAR(20)    NOT NULL,
    offered_at     TIMESTAMPTZ    NOT NULL,
    responded_at   TIMESTAMPTZ,
    version        BIGINT         NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT ck_offer_salary CHECK (salary >= 0)
);

CREATE INDEX ix_offer_application ON recruitment.offer (application_id);
