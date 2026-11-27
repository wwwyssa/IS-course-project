\set ON_ERROR_STOP on
\connect sanatorium
CREATE INDEX IF NOT EXISTS idx_pets_owner_id ON booking.pets (owner_id);
