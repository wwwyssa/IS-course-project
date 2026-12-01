\set ON_ERROR_STOP on
\connect sanatorium
SET search_path = public, pg_catalog;
CREATE INDEX IF NOT EXISTS idx_payments_booking ON payments (booking_id, created_at DESC, payment_id DESC);
CREATE INDEX IF NOT EXISTS idx_payments_created ON payments (created_at DESC, payment_id DESC);
