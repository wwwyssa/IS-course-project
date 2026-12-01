\set ON_ERROR_STOP on
\connect sanatorium
SET search_path = public, pg_catalog;
BEGIN;
\ir ../booking_db/procedures.sql
COMMIT;
