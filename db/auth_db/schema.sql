\set ON_ERROR_STOP on
\connect sanatorium
SET search_path = public, pg_catalog;
BEGIN;
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL CHECK (btrim(full_name) <> ''),
    email VARCHAR(255) UNIQUE NOT NULL CHECK (btrim(email) <> ''),
    phone VARCHAR(50) UNIQUE NOT NULL CHECK (btrim(phone) <> ''),
    role VARCHAR(50) NOT NULL CHECK (role IN ('OWNER', 'VET', 'STAFF', 'ADMIN')),
    is_banned BOOLEAN NOT NULL DEFAULT FALSE,
    telegram_id BIGINT UNIQUE CHECK (telegram_id > 0)
);
COMMIT;
