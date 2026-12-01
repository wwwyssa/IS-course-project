\set ON_ERROR_STOP on
\connect sanatorium
SET search_path = public, pg_catalog;
CREATE INDEX IF NOT EXISTS idx_daily_reports_booking ON daily_reports (booking_id, report_date DESC);


