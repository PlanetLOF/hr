-- Notification module schema (version block 600-699).

CREATE SCHEMA IF NOT EXISTS notification;

CREATE TABLE notification.notification (
    id                    UUID PRIMARY KEY,
    recipient_employee_id UUID         NOT NULL,
    title                 VARCHAR(255) NOT NULL,
    body                  VARCHAR(2000) NOT NULL,
    reference             VARCHAR(100) NOT NULL UNIQUE,
    read_at               TIMESTAMPTZ,
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX ix_notification_recipient
    ON notification.notification (recipient_employee_id, created_at DESC);
