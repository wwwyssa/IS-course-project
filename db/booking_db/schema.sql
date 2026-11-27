\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
CREATE SCHEMA IF NOT EXISTS booking;
CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE booking.pets (
    pet_id SERIAL PRIMARY KEY,
    owner_id INT NOT NULL REFERENCES auth.users(user_id) ON DELETE RESTRICT,
    name VARCHAR(100) NOT NULL CHECK (btrim(name) <> ''),
    species VARCHAR(50) NOT NULL CHECK (btrim(species) <> ''),
    breed VARCHAR(100),
    gender VARCHAR(8) CHECK (gender IN ('Male', 'Female')),
    characteristics TEXT,
    birthday DATE
);

CREATE TABLE booking.room_categories (
    category_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    price_per_day NUMERIC(10,2) NOT NULL CHECK (price_per_day >= 0)
);

CREATE TABLE booking.rooms (
    room_id SERIAL PRIMARY KEY,
    category_id INT NOT NULL REFERENCES booking.room_categories(category_id) ON DELETE RESTRICT,
    room_number VARCHAR(20) UNIQUE NOT NULL,
    is_available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE booking.bookings (
    booking_id SERIAL PRIMARY KEY,
    pet_id INT NOT NULL REFERENCES booking.pets(pet_id) ON DELETE RESTRICT,
    room_id INT NOT NULL REFERENCES booking.rooms(room_id) ON DELETE RESTRICT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'AWAITING_PAYMENT'
        CHECK (status IN ('AWAITING_PAYMENT', 'CONFIRMED', 'CHECKED_IN', 'COMPLETED', 'CANCELLED', 'EXPIRED')),
    room_price_per_day NUMERIC(10,2) NOT NULL CHECK (room_price_per_day >= 0),
    total_amount NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (total_amount >= 0),
    time_pay TIMESTAMPTZ NOT NULL DEFAULT (clock_timestamp() + INTERVAL '30 minutes'),
    CONSTRAINT check_dates CHECK (end_date > start_date),
    CONSTRAINT no_overlapping_room_bookings EXCLUDE USING gist (
        room_id WITH =,
        daterange(start_date, end_date, '[)') WITH &&
    ) WHERE (status IN ('AWAITING_PAYMENT', 'CONFIRMED', 'CHECKED_IN'))
);

CREATE TABLE booking.services (
    service_id SERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    price NUMERIC(10,2) NOT NULL CHECK (price >= 0)
);

CREATE TABLE booking.booking_services (
    booking_id INT NOT NULL REFERENCES booking.bookings(booking_id) ON DELETE CASCADE,
    service_id INT NOT NULL REFERENCES booking.services(service_id) ON DELETE RESTRICT,
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity > 0),
    unit_price NUMERIC(10,2) NOT NULL CHECK (unit_price >= 0),
    PRIMARY KEY (booking_id, service_id)
);

\ir functions.sql
COMMIT;
