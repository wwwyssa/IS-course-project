\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
CREATE TEMP TABLE test_assertions(passed BOOLEAN,description TEXT);
CREATE TEMP TABLE test_errors(statement TEXT,expected_state TEXT);
INSERT INTO bookings(booking_id,pet_id,room_id,start_date,end_date,status,room_price_per_day,total_amount,time_pay) VALUES
(2000000001,1,2,'2090-01-01','2090-01-03','AWAITING_PAYMENT',3500,0,clock_timestamp()+INTERVAL '1 hour'),
(2000000002,1,2,'2090-01-03','2090-01-05','AWAITING_PAYMENT',3500,0,clock_timestamp()-INTERVAL '1 minute'),
(2000000003,1,2,'2090-01-05','2090-01-07','CHECKED_IN',3500,7000,clock_timestamp()-INTERVAL '1 minute'),
(2000000004,1,2,'2090-01-07','2090-01-09','AWAITING_PAYMENT',3500,7000,clock_timestamp()+INTERVAL '1 hour'),
(2000000005,1,2,'2090-01-09','2090-01-11','CONFIRMED',3500,7000,clock_timestamp()-INTERVAL '1 minute');
INSERT INTO booking_services(booking_id,service_id,quantity,unit_price) VALUES (2000000001,1,2,300);
UPDATE room_categories SET price_per_day=9999 WHERE category_id=2;
UPDATE services SET price=9999 WHERE service_id=1;
CALL recalculate_booking_total(2000000001);
CALL recalculate_booking_total(2000000002);
INSERT INTO test_assertions VALUES
((SELECT total_amount=7600 FROM bookings WHERE booking_id=2000000001),'Uses stored room and service prices'),
((SELECT total_amount=7000 FROM bookings WHERE booking_id=2000000002),'No services means only accommodation cost');
UPDATE booking_services SET quantity=3 WHERE booking_id=2000000001;
CALL recalculate_booking_total(2000000001);
CALL recalculate_booking_total(2000000001);
INSERT INTO test_assertions VALUES
((SELECT total_amount=7900 FROM bookings WHERE booking_id=2000000001),'Recalculation reflects quantity and is repeatable');
UPDATE bookings SET discount_percent=10 WHERE booking_id=2000000001;
CALL recalculate_booking_total(2000000001);
CALL recalculate_booking_total(2000000001);
INSERT INTO test_assertions VALUES
((SELECT total_amount=7110 FROM bookings WHERE booking_id=2000000001),'Discount applies to accommodation plus services without compounding');
UPDATE bookings SET discount_percent=33.33 WHERE booking_id=2000000001;
CALL recalculate_booking_total(2000000001);
INSERT INTO test_assertions VALUES
((SELECT total_amount=5266.93 FROM bookings WHERE booking_id=2000000001),'Percentage discount rounds to kopecks');
INSERT INTO bookings(booking_id,pet_id,room_id,start_date,end_date,room_price_per_day,discount_percent,time_pay)
VALUES (2000000006,1,2,'2090-01-11','2090-01-13',3500,100,clock_timestamp()+INTERVAL '1 hour');
CALL recalculate_booking_total(2000000006);
INSERT INTO payments(booking_id,amount,status,idem_key)
VALUES (2000000006,1,'SUCCEEDED','test-procedure-full-discount');
INSERT INTO test_assertions VALUES
((SELECT total_amount=1 AND status='CONFIRMED' FROM bookings WHERE booking_id=2000000006),'100 percent discount charges one ruble and uses existing confirmation trigger');
INSERT INTO payments(booking_id,amount,status,idem_key)
VALUES (2000000004,1,'SUCCEEDED','test-procedure-paid');
UPDATE users SET is_banned=TRUE WHERE user_id=1;
CALL check_out_booking(2000000003);
CALL expire_bookings();
CALL expire_bookings();
INSERT INTO test_assertions VALUES
((SELECT status='COMPLETED' FROM bookings WHERE booking_id=2000000003),'Banned owner can complete a stay'),
((SELECT status='EXPIRED' FROM bookings WHERE booking_id=2000000002),'Expired awaiting booking is released'),
((SELECT status='AWAITING_PAYMENT' FROM bookings WHERE booking_id=2000000001),'Unexpired awaiting booking is unchanged'),
((SELECT status='CONFIRMED' FROM bookings WHERE booking_id=2000000005),'Confirmed booking is not expired'),
((SELECT COUNT(*)=3 FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.prokind='p'),'Three booking procedures installed');
INSERT INTO test_errors VALUES
($q$UPDATE bookings SET discount_percent=101 WHERE booking_id=2000000001$q$,'23514'),
($q$UPDATE bookings SET discount_percent=-1 WHERE booking_id=2000000001$q$,'23514'),
($q$CALL recalculate_booking_total(NULL)$q$,'22023'),
($q$CALL recalculate_booking_total(0)$q$,'22023'),
($q$CALL recalculate_booking_total(2147483647)$q$,'P0002'),
($q$CALL recalculate_booking_total(2000000002)$q$,'23514'),
($q$CALL recalculate_booking_total(2000000003)$q$,'23514'),
($q$CALL recalculate_booking_total(2000000004)$q$,'23514'),
($q$CALL recalculate_booking_total(2000000005)$q$,'23514'),
($q$CALL check_out_booking(NULL)$q$,'22023'),
($q$CALL check_out_booking(-1)$q$,'22023'),
($q$CALL check_out_booking(2147483647)$q$,'P0002'),
($q$CALL check_out_booking(2000000001)$q$,'23514'),
($q$CALL check_out_booking(2000000002)$q$,'23514'),
($q$CALL check_out_booking(2000000003)$q$,'23514'),
($q$CALL check_out_booking(2000000005)$q$,'23514');
\ir helpers.sql
ROLLBACK;
\echo Booking expiration, price snapshots, paid-booking guards and checkout: OK
