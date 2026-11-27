\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
CREATE SCHEMA IF NOT EXISTS payment;
CREATE TABLE payment.payments (
    payment_id SERIAL PRIMARY KEY,
    booking_id INT NOT NULL REFERENCES booking.bookings(booking_id) ON DELETE RESTRICT,
    amount NUMERIC(10,2) NOT NULL CHECK (amount > 0),
    currency CHAR(3) NOT NULL DEFAULT 'RUB' CHECK (currency ~ '^[A-Z]{3}$'),
    status VARCHAR(50) NOT NULL DEFAULT 'CREATING'
        CHECK (status IN ('CREATING', 'PENDING', 'CANCEL_REQUESTED', 'SUCCEEDED', 'FAILED', 'CANCELLED')),
    idem_key VARCHAR(255) UNIQUE NOT NULL CHECK (btrim(idem_key) <> ''),
    provider_payment_id VARCHAR(255) UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    paid_at TIMESTAMPTZ
);

\ir functions.sql
COMMIT;
