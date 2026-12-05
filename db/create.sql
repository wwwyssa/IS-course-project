\set ON_ERROR_STOP on
\connect postgres
SELECT 'CREATE DATABASE sanatorium' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'sanatorium') \gexec
\ir auth_db/schema.sql
\ir booking_db/schema.sql
\ir medical_db/schema.sql
\ir payment_db/schema.sql
\ir booking_db/procedures.sql
BEGIN;
\ir extensions/schema.sql
COMMIT;
\ir indexes.sql
