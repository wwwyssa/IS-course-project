\set ON_ERROR_STOP on

\connect sanatorium
SET search_path = auth, public;
BEGIN;
CREATE TEMP TABLE test_assertions (passed BOOLEAN, description TEXT);
CREATE TEMP TABLE test_errors (statement TEXT, expected_state TEXT);
INSERT INTO test_assertions VALUES
((SELECT role = 'OWNER' FROM users WHERE user_id = 1), 'Owner fixture');
INSERT INTO test_errors VALUES
($q$INSERT INTO users(full_name,email,phone,role) VALUES ('Duplicate','ivanov@mail.com','test-phone','OWNER')$q$, '23505'),
($q$INSERT INTO users(full_name,email,phone,role) VALUES ('Duplicate','test@example.test','+79001112233','OWNER')$q$, '23505'),
($q$INSERT INTO users(full_name,email,phone,role) VALUES ('Invalid','test@example.test','test-phone','UNKNOWN')$q$, '23514');
\ir helpers.sql
ROLLBACK;
\echo Auth constraints: OK

\connect sanatorium
SET search_path = booking, public;
BEGIN;
CREATE TEMP TABLE test_assertions (passed BOOLEAN, description TEXT);
CREATE TEMP TABLE test_errors (statement TEXT, expected_state TEXT);
INSERT INTO test_assertions VALUES
((SELECT total_amount = 12400 AND room_price_per_day = 1500 FROM bookings WHERE booking_id = 1), 'Explicit booking fixture prices'),
((SELECT SUM(quantity * unit_price) = 3400 FROM booking_services WHERE booking_id = 1), 'Explicit service fixture prices'),
((SELECT total_amount = (end_date - start_date) * room_price_per_day
    + (SELECT SUM(quantity * unit_price) FROM booking_services WHERE booking_id = 1)
  FROM bookings WHERE booking_id = 1), 'Fixture total matches its price snapshots');

INSERT INTO bookings(pet_id,room_id,start_date,end_date,room_price_per_day,total_amount)
VALUES (1,1,'2026-06-07','2026-06-08',1500,1500);
INSERT INTO test_assertions VALUES
((SELECT status = 'AWAITING_PAYMENT' AND time_pay > clock_timestamp()
    AND time_pay <= clock_timestamp() + INTERVAL '30 minutes'
  FROM bookings WHERE room_id = 1 AND start_date = '2026-06-07'), 'Default status and payment deadline; adjacent bookings allowed');

-- Catalog updates leave explicitly stored historical prices unchanged.
UPDATE room_categories SET price_per_day = 9999 WHERE category_id = 1;
UPDATE services SET price = 10000 WHERE service_id = 1;
INSERT INTO test_assertions VALUES
((SELECT room_price_per_day = 1500 AND total_amount = 12400 FROM bookings WHERE booking_id = 1), 'Stored booking prices survive catalog changes'),
((SELECT unit_price = 300 FROM booking_services WHERE booking_id = 1 AND service_id = 1), 'Stored service prices survive catalog changes');

INSERT INTO test_errors VALUES
($q$INSERT INTO pets(owner_id,name,species) VALUES (2147483647,'Orphan','Cat')$q$, '23503'),
($q$INSERT INTO bookings(pet_id,room_id,start_date,end_date,room_price_per_day) VALUES (2147483647,1,'2035-01-01','2035-01-03',1500)$q$, '23503'),
($q$INSERT INTO bookings(pet_id,room_id,start_date,end_date,room_price_per_day) VALUES (1,2147483647,'2035-01-01','2035-01-03',1500)$q$, '23503'),
($q$INSERT INTO bookings(pet_id,room_id,start_date,end_date,room_price_per_day) VALUES (1,1,'2035-01-03','2035-01-01',1500)$q$, '23514'),
($q$INSERT INTO bookings(pet_id,room_id,start_date,end_date,status,room_price_per_day) VALUES (1,1,'2035-01-01','2035-01-03','CREATED',1500)$q$, '23514'),
($q$INSERT INTO bookings(pet_id,room_id,start_date,end_date,room_price_per_day) VALUES (1,1,'2026-06-02','2026-06-05',1500)$q$, '23P01'),
($q$INSERT INTO bookings(pet_id,room_id,start_date,end_date) VALUES (1,1,'2035-01-01','2035-01-03')$q$, '23502'),
($q$DELETE FROM services WHERE service_id = 1$q$, '23503'),
($q$INSERT INTO booking_services(booking_id,service_id,quantity,unit_price) VALUES (1,1,1,300)$q$, '23505'),
($q$INSERT INTO booking_services(booking_id,service_id,quantity,unit_price) VALUES (1,2147483647,1,300)$q$, '23503'),
($q$INSERT INTO booking_services(booking_id,service_id,quantity,unit_price) VALUES (1,2,0,800)$q$, '23514');
\ir helpers.sql
ROLLBACK;
\echo Booking constraints, explicit prices and defaults: OK

\connect sanatorium
SET search_path = medical, public;
BEGIN;
CREATE TEMP TABLE test_assertions (passed BOOLEAN, description TEXT);
CREATE TEMP TABLE test_errors (statement TEXT, expected_state TEXT);
INSERT INTO test_assertions VALUES
((SELECT COUNT(*) = 1 FROM pet_medical_cards WHERE pet_id = 1), 'One medical card per pet'),
((SELECT card_id IS NOT NULL AND report_id IS NULL FROM files WHERE file_id = 2), 'Standalone medical document'),
((SELECT card_id IS NULL AND report_id IS NOT NULL FROM files WHERE file_id = 1), 'Report attachment');
INSERT INTO test_errors VALUES
($q$INSERT INTO pet_medical_cards(pet_id) VALUES (1)$q$, '23505'),
($q$INSERT INTO pet_medical_cards(pet_id) VALUES (2147483647)$q$, '23503'),
($q$INSERT INTO daily_reports(booking_id,staff_id,act_status) VALUES (2147483647,3,'OK')$q$, '23503'),
($q$INSERT INTO daily_reports(booking_id,staff_id,act_status) VALUES (1,2147483647,'OK')$q$, '23503'),
($q$INSERT INTO pet_medical_cards(pet_id,ver_status) VALUES (2,'INVALID')$q$, '23514'),
($q$INSERT INTO files(type,s3_object_key) VALUES ('image/jpeg','test/no-owner.jpg')$q$, '23514'),
($q$INSERT INTO files(card_id,report_id,type,s3_object_key) VALUES (1,1,'image/jpeg','test/two-owners.jpg')$q$, '23514'),
($q$INSERT INTO files(report_id,type,s3_object_key) VALUES (2147483647,'image/jpeg','test/orphan.jpg')$q$, '23503'),
($q$INSERT INTO files(report_id,type,s3_object_key) VALUES (1,'image/jpeg','reports/2026/06/barsik_1.jpg')$q$, '23505');
INSERT INTO files(card_id,type,s3_object_key)
VALUES (1,'application/vnd.openxmlformats-officedocument.wordprocessingml.document','test/document.docx');
\ir helpers.sql
ROLLBACK;
\echo Medical cards, file ownership and document metadata: OK

\connect sanatorium
SET search_path = payment, public;
BEGIN;
CREATE TEMP TABLE test_assertions (passed BOOLEAN, description TEXT);
CREATE TEMP TABLE test_errors (statement TEXT, expected_state TEXT);
INSERT INTO test_assertions VALUES
((SELECT status = 'SUCCEEDED' AND amount = 12400 AND paid_at IS NOT NULL FROM payments WHERE payment_id = 1), 'Explicit successful payment fixture'),
((SELECT COUNT(*) = 1 FROM pg_indexes WHERE tablename = 'payments' AND indexdef LIKE '%(idem_key)%'), 'No duplicate idempotency index');
INSERT INTO test_errors VALUES
($q$INSERT INTO payments(booking_id,amount,idem_key) VALUES (1,0,'zero-amount')$q$, '23514'),
($q$INSERT INTO payments(booking_id,amount,idem_key) VALUES (2147483647,1,'missing-booking')$q$, '23503'),
($q$INSERT INTO payments(booking_id,amount,idem_key,status) VALUES (1,1,'invalid-state','SUCCESS')$q$, '23514'),
($q$INSERT INTO payments(booking_id,amount,idem_key) VALUES (1,1,'idem-uuid-string-2026-001')$q$, '23505');
\ir helpers.sql
ROLLBACK;
\echo Payment constraints and explicit payment time: OK

