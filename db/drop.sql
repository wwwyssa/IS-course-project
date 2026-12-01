\set ON_ERROR_STOP on
\connect postgres
-- Destructive: removes the project database, including all project tables and their data.
DROP DATABASE IF EXISTS sanatorium WITH (FORCE);
