-- Time Off module schema (version block 200-299).

CREATE SCHEMA IF NOT EXISTS time_off;

CREATE TABLE time_off.leave_type (
    id                     UUID PRIMARY KEY,
    code                   VARCHAR(32)  NOT NULL UNIQUE,
    name                   VARCHAR(255) NOT NULL,
    paid                   BOOLEAN      NOT NULL DEFAULT TRUE,
    annual_entitlement_days NUMERIC(6, 2) NOT NULL DEFAULT 0,
    active                 BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at             TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at             TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE time_off.time_off_request (
    id            UUID PRIMARY KEY,
    employee_id   UUID         NOT NULL,
    leave_type_id UUID         NOT NULL REFERENCES time_off.leave_type (id),
    start_date    DATE         NOT NULL,
    end_date      DATE         NOT NULL,
    days          NUMERIC(6, 2) NOT NULL,
    reason        VARCHAR(500),
    status        VARCHAR(20)  NOT NULL,
    requested_at  TIMESTAMPTZ  NOT NULL,
    decided_by    VARCHAR(100),
    decided_at    TIMESTAMPTZ,
    version       BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_request_period CHECK (end_date >= start_date),
    CONSTRAINT ck_request_days CHECK (days > 0)
);

CREATE INDEX ix_request_employee ON time_off.time_off_request (employee_id);
CREATE INDEX ix_request_status ON time_off.time_off_request (status);
CREATE INDEX ix_request_period ON time_off.time_off_request (employee_id, start_date, end_date);

-- Append-only balance ledger. Positive entries add to the balance,
-- negative entries consume it. Balance = sum(days) per employee/type.
CREATE TABLE time_off.leave_ledger_entry (
    id             UUID PRIMARY KEY,
    employee_id    UUID         NOT NULL,
    leave_type_id  UUID         NOT NULL REFERENCES time_off.leave_type (id),
    entry_type     VARCHAR(20)  NOT NULL,
    days           NUMERIC(6, 2) NOT NULL,
    effective_date DATE         NOT NULL,
    reference      VARCHAR(100),
    note           VARCHAR(500),
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_ledger_days CHECK (days <> 0)
);

-- Idempotency key for accruals, request usage and cancellations.
CREATE UNIQUE INDEX ux_ledger_reference ON time_off.leave_ledger_entry (reference)
    WHERE reference IS NOT NULL;
CREATE INDEX ix_ledger_employee_type ON time_off.leave_ledger_entry (employee_id, leave_type_id);
