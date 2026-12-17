-- Reporting read models (version block 500-599).
-- Projections are fed by domain events and are idempotent per source id,
-- so at-least-once delivery cannot double count.

CREATE SCHEMA IF NOT EXISTS reporting;

CREATE TABLE reporting.headcount_snapshot (
    id           UUID PRIMARY KEY,
    as_of_date   DATE        NOT NULL UNIQUE,
    active_count INTEGER     NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE reporting.leave_usage_entry (
    id            UUID PRIMARY KEY,
    request_id    UUID          NOT NULL UNIQUE,
    employee_id   UUID          NOT NULL,
    leave_type_id UUID          NOT NULL,
    month_start   DATE          NOT NULL,
    days          NUMERIC(8, 2) NOT NULL,
    cancelled     BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX ix_leave_usage_entry_month ON reporting.leave_usage_entry (month_start);

CREATE TABLE reporting.payroll_cost (
    id            UUID PRIMARY KEY,
    pay_run_id    UUID           NOT NULL UNIQUE,
    period_start  DATE           NOT NULL,
    period_end    DATE           NOT NULL,
    payslip_count INTEGER        NOT NULL,
    total_net     NUMERIC(14, 2) NOT NULL,
    created_at    TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ    NOT NULL DEFAULT now()
);
