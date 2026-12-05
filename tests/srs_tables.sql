\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
SET LOCAL search_path = pg_catalog, public, pg_temp;
CREATE TEMP TABLE test_assertions(passed BOOLEAN, description TEXT);
CREATE TEMP TABLE test_errors(statement TEXT, expected_state TEXT);
UPDATE users SET telegram_id=10000000001 WHERE user_id=1;
INSERT INTO appointments(appointment_id,pet_id,staff_id,service_id,starts_at,ends_at) VALUES
    (2000000000,1,2,2,'2098-01-01 10:00+03','2098-01-01 11:00+03'),
    (2000000001,2,2,2,'2098-01-01 11:00+03','2098-01-01 12:00+03'),
    (2000000002,2,3,2,'2098-01-01 10:00+03','2098-01-01 11:00+03');

INSERT INTO pet_activity_history(activity_id, booking_id, location_id, recorded_by, activity_type, occurred_at)
VALUES
    (2000000000, 1, (SELECT location_id FROM pet_locations WHERE name='Зона прогулок'), 3, 'WALK', '2026-06-02 12:00:00+03'),
    (2000000001, 1, (SELECT location_id FROM pet_locations WHERE name='Место кормления'), 3, 'FEEDING', '2026-06-02 13:00:00+03'),
    (2000000002, 1, (SELECT location_id FROM pet_locations WHERE name='Процедурный кабинет'), 3, 'PROCEDURE', '2026-06-02 14:00:00+03');
INSERT INTO feeding_records(activity_id, food_description, grams)
VALUES (2000000001, 'Dry food; observations go here', 100);

INSERT INTO promo_codes(promo_id, code, discount_percent)
VALUES (2000000000, 'TEST10', 10);
UPDATE promo_codes SET is_active=FALSE WHERE promo_id=2000000000;

INSERT INTO booking_documents(booking_id, payment_id, document_type, document_number, s3_object_key)
VALUES
    (1, NULL, 'CONTRACT', 'test-contract', 'test/documents/contract.pdf'),
    (1, NULL, 'ACT', 'test-act', 'test/documents/act.pdf'),
    (1, 1, 'RECEIPT', 'test-receipt', 'test/documents/receipt.pdf');

INSERT INTO bookings(booking_id, pet_id, room_id, start_date, end_date, room_price_per_day, total_amount)
VALUES (2000000000, 2, 2, '2096-07-01', '2096-07-03', 3500, 7000);
INSERT INTO payments(payment_id, booking_id, amount, idem_key)
VALUES (2000000000, 2000000000, 7000, 'test-srs-other-booking');

INSERT INTO test_assertions VALUES
((SELECT count(*)=3 FROM appointments),'Adjacent visits and different pets with different specialists are allowed'),
((SELECT telegram_id=10000000001 FROM users WHERE user_id=1),'Telegram ID uses BIGINT'),
((SELECT discount_percent=10 AND NOT is_active FROM promo_codes WHERE promo_id=2000000000), 'Percentage promo can be disabled without dates'),
((SELECT count(*)=6 FROM pet_locations WHERE name IN ('Номер','Зона прогулок','Место кормления','Кабинет ветеринара','Процедурный кабинет','Игровая зона')), 'Six predefined places'),
((SELECT specialization IS NOT NULL AND experience_years=5 FROM vet_profiles WHERE user_id=2), 'Veterinarian profile fixture'),
((SELECT array_agg(activity_type ORDER BY occurred_at, activity_id)=ARRAY['WALK','FEEDING','PROCEDURE']::VARCHAR[] FROM pet_activity_history WHERE activity_id BETWEEN 2000000000 AND 2000000002), 'Manual daily activity timeline'),
((SELECT a.booking_id=1 AND a.recorded_by=3 AND l.name='Место кормления' AND f.grams=100
  FROM feeding_records f JOIN pet_activity_history a USING(activity_id) JOIN pet_locations l USING(location_id)
  WHERE f.activity_id=2000000001), 'Feeding inherits stay, place, time and author from its event'),
((SELECT count(*)=3 FROM booking_documents WHERE booking_id=1), 'Contract, act and receipt metadata saved'),
((SELECT count(*)=2 FROM get_pet_files(1)), 'Business documents do not change medical file results');

INSERT INTO test_errors VALUES
($q$UPDATE users SET telegram_id=10000000001 WHERE user_id=2$q$, '23505'),
($q$UPDATE users SET telegram_id=0 WHERE user_id=1$q$, '23514'),
($q$INSERT INTO appointments(pet_id,staff_id,service_id,starts_at,ends_at) VALUES (1,2,2,'2098-01-01 11:30+03','2098-01-01 12:00+03')$q$, '23P01'),
($q$INSERT INTO appointments(pet_id,staff_id,service_id,starts_at,ends_at) VALUES (2,3,2,'2098-01-01 11:30+03','2098-01-01 12:00+03')$q$, '23P01'),
($q$INSERT INTO appointments(pet_id,staff_id,service_id,starts_at,ends_at) VALUES (1,2,2,'2098-01-02 10:00+03','2098-01-02 10:00+03')$q$, '23514'),
($q$INSERT INTO appointments(pet_id,staff_id,service_id,starts_at,ends_at) VALUES (1,2,2147483647,'2098-01-02 10:00+03','2098-01-02 11:00+03')$q$, '23503'),
($q$INSERT INTO feeding_records(activity_id,food_description,grams) VALUES (2147483647,'Food',100)$q$, '23503'),
($q$UPDATE promo_codes SET discount_percent=0 WHERE promo_id=2000000000$q$, '23514'),
($q$INSERT INTO promo_codes(code,discount_percent) VALUES ('TEST10',10)$q$, '23505'),
($q$UPDATE vet_profiles SET rating=5.1 WHERE user_id=2$q$, '23514'),
($q$UPDATE vet_profiles SET experience_years=-1 WHERE user_id=2$q$, '23514'),
($q$INSERT INTO vet_profiles(user_id,specialization) VALUES (2147483647,'Vet')$q$, '23503'),
($q$INSERT INTO pet_locations(name) VALUES ('Номер')$q$, '23505'),
($q$INSERT INTO pet_activity_history(booking_id,location_id,recorded_by,activity_type,occurred_at) VALUES (2147483647,1,3,'WALK',now())$q$, '23503'),
($q$UPDATE feeding_records SET grams=0 WHERE activity_id=2000000001$q$, '23514'),
($q$UPDATE feeding_records SET grams=-1 WHERE activity_id=2000000001$q$, '23514'),
($q$UPDATE promo_codes SET discount_percent=101 WHERE promo_id=2000000000$q$, '23514'),
($q$INSERT INTO promo_codes(code,discount_percent) VALUES ('test10',10)$q$, '23514'),
($q$INSERT INTO booking_documents(booking_id,payment_id,document_type,document_number,s3_object_key) VALUES (1,2000000000,'RECEIPT','wrong-stay','test/wrong-stay')$q$, '23503'),
($q$INSERT INTO booking_documents(booking_id,document_type,document_number,s3_object_key) VALUES (1,'RECEIPT','no-payment','test/no-payment')$q$, '23514'),
($q$INSERT INTO booking_documents(booking_id,document_type,document_number,s3_object_key) VALUES (1,'ACT','duplicate-object','test/documents/contract.pdf')$q$, '23505'),
($q$INSERT INTO booking_documents(booking_id,document_type,document_number,s3_object_key) VALUES (1,'CONTRACT','test-contract','test/duplicate-number')$q$, '23505'),
($q$DELETE FROM payments WHERE payment_id=1$q$, '23503'),
($q$DELETE FROM pet_activity_history WHERE activity_id=2000000001$q$, '23503');
\ir helpers.sql
DELETE FROM appointments WHERE appointment_id=2000000000;
INSERT INTO appointments(pet_id,staff_id,service_id,starts_at,ends_at)
VALUES (1,2,2,'2098-01-01 10:00+03','2098-01-01 11:00+03');
ROLLBACK;
\echo SRS additions: activity history, feeding, vets, percentage promos and documents: OK
