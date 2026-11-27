\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
CREATE TEMP TABLE test_assertions(passed BOOLEAN,description TEXT);
CREATE TEMP TABLE test_errors(statement TEXT,expected_state TEXT);
INSERT INTO booking.bookings(booking_id,pet_id,room_id,start_date,end_date,room_price_per_day,total_amount)
VALUES (2000000000,1,2,'2098-01-01','2098-01-03',3500,7000);
UPDATE auth.users SET is_banned=TRUE WHERE user_id=1;
INSERT INTO test_errors VALUES
($q$INSERT INTO booking.bookings(pet_id,room_id,start_date,end_date,room_price_per_day) VALUES (1,2,'2098-02-01','2098-02-03',3500)$q$,'23514'),
($q$UPDATE booking.bookings SET end_date=end_date+1 WHERE booking_id=1$q$,'23514'),
($q$UPDATE booking.bookings SET start_date=start_date-1 WHERE booking_id=1$q$,'23514'),
($q$UPDATE booking.bookings SET pet_id=2 WHERE booking_id=1$q$,'23514'),
($q$UPDATE booking.bookings SET status='CHECKED_IN' WHERE booking_id=1$q$,'23514'),
($q$UPDATE booking.bookings SET status='CONFIRMED' WHERE booking_id=2000000000$q$,'23514'),
($q$INSERT INTO booking.booking_services(booking_id,service_id,quantity,unit_price) VALUES (2000000000,1,1,300)$q$,'23514'),
($q$UPDATE booking.booking_services SET quantity=quantity+1 WHERE booking_id=1 AND service_id=1$q$,'23514');
\ir helpers.sql
INSERT INTO payment.payments(booking_id,amount,status,idem_key)
VALUES (2000000000,7000,'SUCCEEDED','test-banned-owner');
INSERT INTO test_assertions VALUES
((SELECT status='AWAITING_PAYMENT' FROM booking.bookings WHERE booking_id=2000000000),'Banned owner is not confirmed after payment'),
((SELECT status='SUCCEEDED' FROM payment.payments WHERE idem_key='test-banned-owner'),'Successful payment is retained');
UPDATE booking.booking_services SET quantity=quantity-1 WHERE booking_id=1 AND service_id=1;
DELETE FROM booking.booking_services WHERE booking_id=1;
UPDATE booking.bookings SET status='COMPLETED' WHERE booking_id=1;
UPDATE booking.bookings SET status='CANCELLED' WHERE booking_id=2000000000;
INSERT INTO medical.daily_reports(booking_id,staff_id,act_status) VALUES (1,3,'Care continues');
INSERT INTO test_assertions VALUES
((SELECT status='COMPLETED' FROM booking.bookings WHERE booking_id=1),'Checkout allowed'),
((SELECT status='CANCELLED' FROM booking.bookings WHERE booking_id=2000000000),'Cancellation allowed');
DELETE FROM test_errors;
\ir helpers.sql
UPDATE auth.users SET is_banned=FALSE WHERE user_id=1;
INSERT INTO booking.bookings(pet_id,room_id,start_date,end_date,room_price_per_day,total_amount)
VALUES (1,2,'2098-03-01','2098-03-03',3500,7000);
ROLLBACK;
\echo Owner ban guards, allowed operations, successful payments and unban: OK
