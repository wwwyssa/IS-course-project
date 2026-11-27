\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
INSERT INTO booking.pets (pet_id, owner_id, name, species, gender, characteristics, birthday) VALUES
(1, 1, 'Барсик', 'Кошка', 'Male', 'Спокойный, привит', '2022-05-10'),
(2, 1, 'Рекс', 'Собака', 'Male', 'Активный, любит играть', '2021-08-15')
ON CONFLICT (pet_id) DO NOTHING;
INSERT INTO booking.room_categories (category_id, name, price_per_day) VALUES
(1, 'Стандарт для кошек', 1500), (2, 'Люкс для собак', 3500)
ON CONFLICT (category_id) DO NOTHING;
INSERT INTO booking.rooms (room_id, category_id, room_number) VALUES
(1, 1, 'C-101'), (2, 2, 'D-201') ON CONFLICT (room_id) DO NOTHING;
INSERT INTO booking.services (service_id, name, price) VALUES
(1, 'Индивидуальный рацион', 300), (2, 'Ежедневный груминг', 800)
ON CONFLICT (service_id) DO NOTHING;
INSERT INTO booking.bookings (booking_id, pet_id, room_id, start_date, end_date, status, room_price_per_day, total_amount)
VALUES (1, 1, 1, '2026-06-01', '2026-06-07', 'CONFIRMED', 1500, 12400)
ON CONFLICT (booking_id) DO NOTHING;
INSERT INTO booking.booking_services (booking_id, service_id, quantity, unit_price) VALUES
(1, 1, 6, 300), (1, 2, 2, 800) ON CONFLICT (booking_id, service_id) DO NOTHING;
SELECT setval(pg_get_serial_sequence('booking.pets','pet_id'), (SELECT MAX(pet_id) FROM booking.pets));
SELECT setval(pg_get_serial_sequence('booking.room_categories','category_id'), (SELECT MAX(category_id) FROM booking.room_categories));
SELECT setval(pg_get_serial_sequence('booking.rooms','room_id'), (SELECT MAX(room_id) FROM booking.rooms));
SELECT setval(pg_get_serial_sequence('booking.services','service_id'), (SELECT MAX(service_id) FROM booking.services));
SELECT setval(pg_get_serial_sequence('booking.bookings','booking_id'), (SELECT MAX(booking_id) FROM booking.bookings));
COMMIT;
