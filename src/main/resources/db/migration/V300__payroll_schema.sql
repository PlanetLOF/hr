-- Payroll module schema (version block 300-399).

CREATE SCHEMA IF NOT EXISTS payroll;

CREATE TABLE payroll.compensation (
    id             UUID PRIMARY KEY,
    employee_id    UUID           NOT NULL,
    base_salary    NUMERIC(14, 2) NOT NULL,
    currency       CHAR(3)        NOT NULL,
    effective_from DATE           NOT NULL,
    effective_to   DATE,
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT ck_compensation_salary CHECK (base_salary >= 0),
    CONSTRAINT ck_compensation_period CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE INDEX ix_compensation_employee ON payroll.compensation (employee_id, effective_from);

-- Annual PIT schedule, effective-dated. Rate is a fraction (0.05 = 5%).
CREATE TABLE payroll.tax_bracket (
    id             UUID PRIMARY KEY,
    effective_from DATE          NOT NULL,
    lower_bound    NUMERIC(14, 2) NOT NULL,
    upper_bound    NUMERIC(14, 2),
    rate           NUMERIC(5, 4) NOT NULL,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_tax_bracket_bounds CHECK (lower_bound >= 0 AND (upper_bound IS NULL OR upper_bound > lower_bound)),
    CONSTRAINT ck_tax_bracket_rate CHECK (rate >= 0 AND rate <= 1)
);

CREATE INDEX ix_tax_bracket_effective ON payroll.tax_bracket (effective_from, lower_bound);

CREATE TABLE payroll.social_security_rate (
    id             UUID PRIMARY KEY,
    effective_from DATE          NOT NULL UNIQUE,
    employee_rate  NUMERIC(5, 4) NOT NULL,
    employer_rate  NUMERIC(5, 4) NOT NULL,
    wage_ceiling   NUMERIC(14, 2) NOT NULL,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_ss_rates CHECK (employee_rate >= 0 AND employee_rate <= 1
        AND employer_rate >= 0 AND employer_rate <= 1 AND wage_ceiling >= 0)
);

CREATE TABLE payroll.pay_run (
    id                  UUID PRIMARY KEY,
    period_start        DATE          NOT NULL,
    period_end          DATE          NOT NULL,
    status              VARCHAR(20)   NOT NULL,
    overtime_multiplier NUMERIC(4, 2) NOT NULL,
    calculated_at       TIMESTAMPTZ,
    approved_by         VARCHAR(100),
    approved_at         TIMESTAMPTZ,
    paid_at             TIMESTAMPTZ,
    closed_at           TIMESTAMPTZ,
    version             BIGINT        NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_pay_run_period CHECK (period_end >= period_start),
    CONSTRAINT ck_pay_run_multiplier CHECK (overtime_multiplier > 0)
);

CREATE UNIQUE INDEX ux_pay_run_period ON payroll.pay_run (period_start, period_end);

CREATE TABLE payroll.payslip (
    id                       UUID PRIMARY KEY,
    pay_run_id               UUID           NOT NULL REFERENCES payroll.pay_run (id),
    employee_id              UUID           NOT NULL,
    currency                 CHAR(3)        NOT NULL,
    gross_amount             NUMERIC(14, 2) NOT NULL,
    deductions               NUMERIC(14, 2) NOT NULL,
    net_amount               NUMERIC(14, 2) NOT NULL,
    employer_social_security NUMERIC(14, 2) NOT NULL,
    generated_at             TIMESTAMPTZ    NOT NULL,
    created_at               TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at               TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX ix_payslip_run ON payroll.payslip (pay_run_id);
CREATE INDEX ix_payslip_employee ON payroll.payslip (employee_id);

CREATE TABLE payroll.payslip_line (
    id          UUID PRIMARY KEY,
    payslip_id  UUID           NOT NULL REFERENCES payroll.payslip (id) ON DELETE CASCADE,
    component   VARCHAR(32)    NOT NULL,
    description VARCHAR(255)   NOT NULL,
    amount      NUMERIC(14, 2) NOT NULL,
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX ix_payslip_line_payslip ON payroll.payslip_line (payslip_id);

-- Inputs received from other modules through events.
CREATE TABLE payroll.attendance_input (
    id               UUID PRIMARY KEY,
    timesheet_id     UUID         NOT NULL UNIQUE,
    employee_id      UUID         NOT NULL,
    period_start     DATE         NOT NULL,
    period_end       DATE         NOT NULL,
    worked_minutes   INTEGER      NOT NULL,
    overtime_minutes INTEGER      NOT NULL,
    absence_days     NUMERIC(6, 2) NOT NULL,
    received_at      TIMESTAMPTZ  NOT NULL,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX ix_attendance_input_employee ON payroll.attendance_input (employee_id, period_start, period_end);

CREATE TABLE payroll.leave_input (
    id          UUID PRIMARY KEY,
    request_id  UUID         NOT NULL UNIQUE,
    employee_id UUID         NOT NULL,
    start_date  DATE         NOT NULL,
    end_date    DATE         NOT NULL,
    days        NUMERIC(6, 2) NOT NULL,
    paid        BOOLEAN      NOT NULL,
    cancelled   BOOLEAN      NOT NULL DEFAULT FALSE,
    received_at TIMESTAMPTZ  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX ix_leave_input_employee ON payroll.leave_input (employee_id, start_date, end_date);
