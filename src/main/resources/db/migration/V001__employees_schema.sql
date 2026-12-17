-- Employees module schema.
-- Migration version blocks are reserved per module:
--   employees 1-99, attendance 100-199, timeoff 200-299,
--   payroll 300-399, recruitment 400-499, platform 900-999.

CREATE SCHEMA IF NOT EXISTS employees;

CREATE TABLE employees.org_unit (
    id         UUID PRIMARY KEY,
    code       VARCHAR(32)  NOT NULL UNIQUE,
    name       VARCHAR(255) NOT NULL,
    parent_id  UUID,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE employees.position (
    id          UUID PRIMARY KEY,
    code        VARCHAR(32)  NOT NULL UNIQUE,
    title       VARCHAR(255) NOT NULL,
    org_unit_id UUID,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE employees.location (
    id         UUID PRIMARY KEY,
    code       VARCHAR(32)  NOT NULL UNIQUE,
    name       VARCHAR(255) NOT NULL,
    time_zone  VARCHAR(64)  NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE employees.employee (
    id               UUID PRIMARY KEY,
    employee_number  VARCHAR(32)  NOT NULL UNIQUE,
    first_name       VARCHAR(100) NOT NULL,
    last_name        VARCHAR(100) NOT NULL,
    email            VARCHAR(255) NOT NULL,
    status           VARCHAR(20)  NOT NULL,
    hire_date        DATE         NOT NULL,
    termination_date DATE,
    version          BIGINT       NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_employee_email_lower ON employees.employee (lower(email));

CREATE TABLE employees.employment_contract (
    id           UUID PRIMARY KEY,
    employee_id  UUID        NOT NULL REFERENCES employees.employee (id) ON DELETE CASCADE,
    type         VARCHAR(20) NOT NULL,
    start_date   DATE        NOT NULL,
    end_date     DATE,
    weekly_hours NUMERIC(5, 2) NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_contract_employee ON employees.employment_contract (employee_id);

CREATE TABLE employees.assignment (
    id           UUID PRIMARY KEY,
    employee_id  UUID NOT NULL REFERENCES employees.employee (id) ON DELETE CASCADE,
    org_unit_id  UUID,
    position_id  UUID,
    manager_id   UUID,
    valid_from   DATE NOT NULL,
    valid_to     DATE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_assignment_employee ON employees.assignment (employee_id);
CREATE INDEX ix_assignment_manager ON employees.assignment (manager_id);
