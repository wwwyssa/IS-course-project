-- Additional tables in the shared public schema, loaded by create.sql.
SET search_path = public, pg_catalog;

CREATE TABLE IF NOT EXISTS vet_profiles (
    user_id INT PRIMARY KEY REFERENCES users(user_id) ON DELETE RESTRICT,
    specialization TEXT NOT NULL CHECK (btrim(specialization) <> ''),
    experience_years INT NOT NULL DEFAULT 0 CHECK (experience_years >= 0),
    biography TEXT,
    rating NUMERIC(3,2) CHECK (rating BETWEEN 0 AND 5),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- One appointment is one pet's visit to one specialist for one service.
-- Cancellation deletes the row. Intervals are [starts_at, ends_at).
CREATE TABLE IF NOT EXISTS appointments (
    appointment_id SERIAL PRIMARY KEY,
    pet_id INT NOT NULL REFERENCES pets(pet_id) ON DELETE RESTRICT,
    staff_id INT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
    service_id INT NOT NULL REFERENCES services(service_id) ON DELETE RESTRICT,
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    CHECK (ends_at > starts_at),
    CONSTRAINT no_overlapping_staff_appointments EXCLUDE USING gist (
        staff_id WITH =, tstzrange(starts_at, ends_at, '[)') WITH &&
    ),
    CONSTRAINT no_overlapping_pet_appointments EXCLUDE USING gist (
        pet_id WITH =, tstzrange(starts_at, ends_at, '[)') WITH &&
    )
);
CREATE INDEX IF NOT EXISTS idx_appointments_service ON appointments(service_id);

CREATE TABLE IF NOT EXISTS pet_locations (
    location_id SERIAL PRIMARY KEY,
    name VARCHAR(150) UNIQUE NOT NULL CHECK (btrim(name) <> '')
);

-- Manual observations, not scheduled appointments or GPS coordinates.
CREATE TABLE IF NOT EXISTS pet_activity_history (
    activity_id SERIAL PRIMARY KEY,
    booking_id INT NOT NULL REFERENCES bookings(booking_id) ON DELETE RESTRICT,
    location_id INT NOT NULL REFERENCES pet_locations(location_id) ON DELETE RESTRICT,
    recorded_by INT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
    activity_type VARCHAR(30) NOT NULL CHECK (activity_type IN (
        'IN_ROOM', 'WALK', 'FEEDING', 'VET_VISIT', 'PROCEDURE', 'PLAY', 'OTHER'
    )),
    occurred_at TIMESTAMPTZ NOT NULL,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp()
);

-- Details share the event's stay, author, place and time.
-- The service must verify that the referenced event has type FEEDING.
CREATE TABLE IF NOT EXISTS feeding_records (
    activity_id INT PRIMARY KEY REFERENCES pet_activity_history(activity_id) ON DELETE RESTRICT,
    food_description TEXT NOT NULL CHECK (btrim(food_description) <> ''),
    grams NUMERIC(10,2) NOT NULL CHECK (grams > 0)
);

CREATE TABLE IF NOT EXISTS promo_codes (
    promo_id SERIAL PRIMARY KEY,
    code VARCHAR(100) UNIQUE NOT NULL CHECK (code = upper(btrim(code)) AND code <> ''),
    discount_percent NUMERIC(5,2) NOT NULL CHECK (discount_percent > 0 AND discount_percent <= 100),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- The composite FK prevents a document referencing a payment for another stay.
CREATE UNIQUE INDEX IF NOT EXISTS idx_payments_id_booking ON payments(payment_id, booking_id);
CREATE TABLE IF NOT EXISTS booking_documents (
    document_id SERIAL PRIMARY KEY,
    booking_id INT NOT NULL REFERENCES bookings(booking_id) ON DELETE RESTRICT,
    payment_id INT,
    document_type VARCHAR(10) NOT NULL CHECK (document_type IN ('CONTRACT', 'ACT', 'RECEIPT')),
    document_number VARCHAR(100) NOT NULL CHECK (btrim(document_number) <> ''),
    issued_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    mime_type VARCHAR(150) NOT NULL DEFAULT 'application/pdf' CHECK (btrim(mime_type) <> ''),
    bucket VARCHAR(128) NOT NULL DEFAULT 'sanatorium-private' CHECK (btrim(bucket) <> ''),
    s3_object_key TEXT NOT NULL CHECK (btrim(s3_object_key) <> ''),
    original_name TEXT,
    size_bytes BIGINT CHECK (size_bytes >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    UNIQUE (document_type, document_number),
    UNIQUE (bucket, s3_object_key),
    CHECK (document_type <> 'RECEIPT' OR payment_id IS NOT NULL),
    FOREIGN KEY (payment_id, booking_id) REFERENCES payments(payment_id, booking_id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_activity_booking_time
    ON pet_activity_history(booking_id, occurred_at DESC, activity_id DESC);
CREATE INDEX IF NOT EXISTS idx_activity_location ON pet_activity_history(location_id);
CREATE INDEX IF NOT EXISTS idx_activity_author ON pet_activity_history(recorded_by);
CREATE INDEX IF NOT EXISTS idx_documents_booking ON booking_documents(booking_id, issued_at DESC);
CREATE INDEX IF NOT EXISTS idx_documents_payment ON booking_documents(payment_id, booking_id);

