-- Audit module schema (version block 700-799).
-- Append-only trail of mutating API calls: actor, action, outcome.

CREATE SCHEMA IF NOT EXISTS audit;

CREATE TABLE audit.audit_entry (
    id          UUID PRIMARY KEY,
    occurred_at TIMESTAMPTZ  NOT NULL,
    actor       VARCHAR(255),
    http_method VARCHAR(10)  NOT NULL,
    path        VARCHAR(500) NOT NULL,
    status      INTEGER      NOT NULL
);

CREATE INDEX ix_audit_entry_occurred_at ON audit.audit_entry (occurred_at DESC);
CREATE INDEX ix_audit_entry_actor ON audit.audit_entry (actor);
