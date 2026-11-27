\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
ALTER TABLE auth.users ADD COLUMN IF NOT EXISTS is_banned BOOLEAN NOT NULL DEFAULT FALSE;
\ir ../booking_db/functions.sql
\ir ../payment_db/functions.sql
COMMIT;
