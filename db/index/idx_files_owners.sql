\set ON_ERROR_STOP on
\connect sanatorium
CREATE INDEX IF NOT EXISTS idx_files_card ON medical.files (card_id) WHERE card_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_files_report ON medical.files (report_id) WHERE report_id IS NOT NULL;
