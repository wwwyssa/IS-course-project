\set ON_ERROR_STOP on
\connect postgres
-- Destructive: removes the project database, including all four schemas and their data.
DROP DATABASE IF EXISTS sanatorium WITH (FORCE);
