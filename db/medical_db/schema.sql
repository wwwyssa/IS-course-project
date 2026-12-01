\set ON_ERROR_STOP on
\connect sanatorium
SET search_path = public, pg_catalog;
BEGIN;
CREATE TABLE pet_medical_cards (
    card_id SERIAL PRIMARY KEY,
    pet_id INT UNIQUE NOT NULL REFERENCES pets(pet_id) ON DELETE RESTRICT,
    allergies TEXT,
    ver_status VARCHAR(50) NOT NULL DEFAULT 'PENDING'
        CHECK (ver_status IN ('PENDING', 'VERIFIED', 'REJECTED'))
);

CREATE TABLE daily_reports (
    report_id SERIAL PRIMARY KEY,
    booking_id INT NOT NULL REFERENCES bookings(booking_id) ON DELETE RESTRICT,
    staff_id INT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
    act_status VARCHAR(100) NOT NULL,
    report_text TEXT,
    report_date DATE NOT NULL DEFAULT CURRENT_DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp()
);

CREATE TABLE files (
    file_id SERIAL PRIMARY KEY,
    card_id INT REFERENCES pet_medical_cards(card_id) ON DELETE CASCADE,
    report_id INT REFERENCES daily_reports(report_id) ON DELETE CASCADE,
    type VARCHAR(150) NOT NULL CHECK (btrim(type) <> ''),
    bucket VARCHAR(128) NOT NULL DEFAULT 'sanatorium-private' CHECK (btrim(bucket) <> ''),
    s3_object_key TEXT NOT NULL CHECK (btrim(s3_object_key) <> ''),
    original_name TEXT,
    size_bytes BIGINT CHECK (size_bytes >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT unique_stored_object UNIQUE (bucket, s3_object_key),

    CONSTRAINT check_file_owner CHECK ((card_id IS NOT NULL) <> (report_id IS NOT NULL))
);
\ir functions.sql
COMMIT;
