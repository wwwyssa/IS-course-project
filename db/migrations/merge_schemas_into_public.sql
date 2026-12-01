\set ON_ERROR_STOP on
\connect sanatorium
SET search_path = public, pg_catalog;
BEGIN;
SET LOCAL search_path = pg_catalog, public;

-- ALTER TABLE also moves owned sequences, indexes and constraints.
-- A conflicting public name raises an error and rolls back the whole migration.
DO $$
DECLARE r RECORD;
BEGIN
    FOR r IN
        SELECT n.nspname,c.relname FROM pg_class c
        JOIN pg_namespace n ON n.oid=c.relnamespace
        WHERE n.nspname IN ('auth','booking','medical','payment')
          AND c.relkind IN ('r','p')
        ORDER BY n.nspname,c.relname
    LOOP
        EXECUTE format('ALTER TABLE %I.%I SET SCHEMA public',r.nspname,r.relname);
    END LOOP;
    FOR r IN
        SELECT p.oid,p.prokind FROM pg_proc p
        JOIN pg_namespace n ON n.oid=p.pronamespace
        WHERE n.nspname IN ('auth','booking','medical','payment')
          AND p.prokind IN ('f','p')
    LOOP
        EXECUTE format('ALTER %s %s SET SCHEMA public',
            CASE WHEN r.prokind='p' THEN 'PROCEDURE' ELSE 'FUNCTION' END,
            r.oid::regprocedure);
    END LOOP;
END;
$$;

-- Replace textual references inside routine bodies with the new public names.
\ir ../booking_db/functions.sql
\ir ../payment_db/functions.sql
\ir ../medical_db/functions.sql
\ir ../booking_db/procedures.sql

-- RESTRICT is intentional: unexpected objects are never removed with CASCADE.
DROP SCHEMA IF EXISTS auth, booking, medical, payment RESTRICT;
COMMIT;
