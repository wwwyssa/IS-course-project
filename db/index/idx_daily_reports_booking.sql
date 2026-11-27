\set ON_ERROR_STOP on
\connect sanatorium
CREATE INDEX IF NOT EXISTS idx_daily_reports_booking ON medical.daily_reports (booking_id, report_date DESC);


-- todo report index

-- indexes for foreign keys;
