\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
\ir ../medical_db/functions.sql
COMMIT;
