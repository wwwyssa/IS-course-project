\set ON_ERROR_STOP on
\connect sanatorium
CREATE INDEX IF NOT EXISTS idx_payments_booking ON payment.payments (booking_id, created_at DESC, payment_id DESC);
CREATE INDEX IF NOT EXISTS idx_payments_created ON payment.payments (created_at DESC, payment_id DESC);
