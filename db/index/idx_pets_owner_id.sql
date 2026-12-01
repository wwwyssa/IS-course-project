\set ON_ERROR_STOP on
\connect sanatorium
SET search_path = public, pg_catalog;
CREATE INDEX IF NOT EXISTS idx_pets_owner_id ON pets (owner_id);
