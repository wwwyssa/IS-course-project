\set ON_ERROR_STOP on
\connect sanatorium
SET search_path = public, pg_catalog;
CREATE INDEX IF NOT EXISTS idx_files_card ON files (card_id) WHERE card_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_files_report ON files (report_id) WHERE report_id IS NOT NULL;
