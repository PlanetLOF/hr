-- Attendance module schema (version block 100-199).

CREATE SCHEMA IF NOT EXISTS attendance;

CREATE TABLE attendance.holiday (
    id           UUID PRIMARY KEY,
    holiday_date DATE         NOT NULL,
    name         VARCHAR(255) NOT NULL,
    location_id  UUID,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_holiday_date_location
    ON attendance.holiday (holiday_date, location_id) NULLS NOT DISTINCT;

CREATE TABLE attendance.work_schedule (
    id             UUID PRIMARY KEY,
    employee_id    UUID        NOT NULL,
    daily_minutes  INTEGER     NOT NULL,
    effective_from DATE        NOT NULL,
    effective_to   DATE,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_schedule_minutes CHECK (daily_minutes > 0 AND daily_minutes <= 1440),
    CONSTRAINT ck_schedule_period CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE INDEX ix_schedule_employee ON attendance.work_schedule (employee_id, effective_from);

CREATE TABLE attendance.clock_event (
    id          UUID PRIMARY KEY,
    employee_id UUID        NOT NULL,
    event_type  VARCHAR(10) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    source      VARCHAR(20) NOT NULL,
    note        VARCHAR(500),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_clock_employee_time ON attendance.clock_event (employee_id, occurred_at);

CREATE TABLE attendance.absence (
    id            UUID PRIMARY KEY,
    request_id    UUID         NOT NULL UNIQUE,
    employee_id   UUID         NOT NULL,
    leave_type_id UUID         NOT NULL,
    start_date    DATE         NOT NULL,
    end_date      DATE         NOT NULL,
    days          NUMERIC(6, 2) NOT NULL,
    paid          BOOLEAN      NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_absence_period CHECK (end_date >= start_date)
);

CREATE INDEX ix_absence_employee ON attendance.absence (employee_id, start_date, end_date);

CREATE TABLE attendance.timesheet (
    id                UUID PRIMARY KEY,
    employee_id       UUID         NOT NULL,
    period_start      DATE         NOT NULL,
    period_end        DATE         NOT NULL,
    status            VARCHAR(20)  NOT NULL,
    worked_minutes    INTEGER      NOT NULL,
    scheduled_minutes INTEGER      NOT NULL,
    overtime_minutes  INTEGER      NOT NULL,
    absence_days      NUMERIC(6, 2) NOT NULL,
    submitted_at      TIMESTAMPTZ,
    approved_by       VARCHAR(100),
    approved_at       TIMESTAMPTZ,
    version           BIGINT       NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_timesheet_period CHECK (period_end >= period_start)
);

CREATE UNIQUE INDEX ux_timesheet_period
    ON attendance.timesheet (employee_id, period_start, period_end);
