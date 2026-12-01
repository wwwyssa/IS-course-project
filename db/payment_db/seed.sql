\set ON_ERROR_STOP on
\connect sanatorium
SET search_path = public, pg_catalog;
BEGIN;
INSERT INTO payments (payment_id, booking_id, amount, status, idem_key, provider_payment_id, paid_at)
VALUES (1, 1, 12400, 'SUCCEEDED', 'idem-uuid-string-2026-001', 'demo-provider-payment-1', '2026-05-31 12:00:00+03')
ON CONFLICT (payment_id) DO NOTHING;
SELECT setval(pg_get_serial_sequence('payments','payment_id'), (SELECT MAX(payment_id) FROM payments));
COMMIT;
