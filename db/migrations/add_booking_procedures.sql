\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
\ir ../booking_db/procedures.sql
COMMIT;
