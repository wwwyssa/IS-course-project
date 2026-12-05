\set ON_ERROR_STOP on
-- Recreate sanatorium from scratch, removing all existing project data.
\ir drop.sql
\ir create.sql
