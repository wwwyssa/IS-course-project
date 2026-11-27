\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
SET LOCAL search_path = pg_catalog;
CREATE TEMP TABLE test_assertions (passed BOOLEAN, description TEXT);
CREATE TEMP TABLE test_errors (statement TEXT, expected_state TEXT);

DO $$
DECLARE
    v_room INT;
    v_booking INT;
    v_other_booking INT;
    v_payment INT;
    v_first INT;
    v_second INT;
    v_third INT;
    v_ids INT[];
    v_row_version TEXT;
    v_case RECORD;
    v_day INT := 10;
BEGIN
    INSERT INTO booking.rooms(category_id,room_number)
    VALUES (1,'TEST-PAYMENT-FLOW') RETURNING room_id INTO v_room;
    INSERT INTO booking.bookings(pet_id,room_id,start_date,end_date,room_price_per_day,total_amount)
    VALUES (1,v_room,CURRENT_DATE+v_day,CURRENT_DATE+v_day+2,1500,3000)
    RETURNING booking_id INTO v_booking;
    INSERT INTO payment.payments(booking_id,amount,idem_key,status)
    VALUES (v_booking,3000,'test-payment-update','PENDING') RETURNING payment_id INTO v_payment;
    IF (SELECT status FROM booking.bookings WHERE booking_id=v_booking) <> 'AWAITING_PAYMENT' THEN
        RAISE EXCEPTION 'Pending payment confirmed the booking';
    END IF;

    -- Trigger changes participate in the same transaction as the payment update.
    BEGIN
        UPDATE payment.payments SET status='SUCCEEDED',paid_at=clock_timestamp() WHERE payment_id=v_payment;
        IF (SELECT status FROM booking.bookings WHERE booking_id=v_booking) <> 'CONFIRMED' THEN
            RAISE EXCEPTION 'Successful payment did not confirm its booking';
        END IF;
        RAISE EXCEPTION 'Roll back the payment and trigger changes' USING ERRCODE='ZT001';
    EXCEPTION WHEN SQLSTATE 'ZT001' THEN
        NULL;
    END;
    IF (SELECT status FROM booking.bookings WHERE booking_id=v_booking) <> 'AWAITING_PAYMENT'
       OR (SELECT status FROM payment.payments WHERE payment_id=v_payment) <> 'PENDING' THEN
        RAISE EXCEPTION 'Payment and booking changes did not roll back together';
    END IF;

    UPDATE payment.payments SET status='SUCCEEDED',paid_at=clock_timestamp() WHERE payment_id=v_payment;
    IF (SELECT status FROM booking.bookings WHERE booking_id=v_booking) <> 'CONFIRMED' THEN
        RAISE EXCEPTION 'Successful payment did not confirm its booking';
    END IF;
    SELECT ctid::TEXT INTO v_row_version FROM booking.bookings WHERE booking_id=v_booking;
    UPDATE payment.payments SET status='SUCCEEDED' WHERE payment_id=v_payment;
    IF (SELECT ctid::TEXT FROM booking.bookings WHERE booking_id=v_booking) <> v_row_version THEN
        RAISE EXCEPTION 'Repeated success rewrote the booking';
    END IF;

    v_day := v_day + 3;
    INSERT INTO booking.bookings(pet_id,room_id,start_date,end_date,room_price_per_day,total_amount)
    VALUES (1,v_room,CURRENT_DATE+v_day,CURRENT_DATE+v_day+2,1500,3000)
    RETURNING booking_id INTO v_other_booking;
    INSERT INTO payment.payments(booking_id,amount,idem_key,status,paid_at)
    VALUES (v_other_booking,3000,'test-payment-insert','SUCCEEDED',clock_timestamp());
    IF (SELECT status FROM booking.bookings WHERE booking_id=v_other_booking) <> 'CONFIRMED' THEN
        RAISE EXCEPTION 'Inserting a successful payment did not confirm its booking';
    END IF;

    FOR v_case IN SELECT * FROM (VALUES
        ('cancelled','CANCELLED',3000,'RUB',FALSE),
        ('expired','EXPIRED',3000,'RUB',FALSE),
        ('checked-in','CHECKED_IN',3000,'RUB',FALSE),
        ('completed','COMPLETED',3000,'RUB',FALSE),
        ('confirmed','CONFIRMED',3000,'RUB',FALSE),
        ('late','AWAITING_PAYMENT',3000,'RUB',TRUE),
        ('amount','AWAITING_PAYMENT',2999,'RUB',FALSE),
        ('currency','AWAITING_PAYMENT',3000,'USD',FALSE)
    ) AS cases(label,booking_status,amount,currency,late) LOOP
        v_day := v_day + 3;
        INSERT INTO booking.bookings(pet_id,room_id,start_date,end_date,status,
                                     room_price_per_day,total_amount,time_pay)
        VALUES (1,v_room,CURRENT_DATE+v_day,CURRENT_DATE+v_day+2,v_case.booking_status,1500,3000,
                clock_timestamp() + CASE WHEN v_case.late THEN INTERVAL '-1 minute' ELSE INTERVAL '30 minutes' END)
        RETURNING booking_id INTO v_other_booking;
        INSERT INTO payment.payments(booking_id,amount,currency,idem_key,status)
        VALUES (v_other_booking,v_case.amount,v_case.currency,'test-payment-'||v_case.label,'PENDING')
        RETURNING payment_id INTO v_payment;
        UPDATE payment.payments SET status='SUCCEEDED',paid_at=clock_timestamp() WHERE payment_id=v_payment;
        IF (SELECT status FROM booking.bookings WHERE booking_id=v_other_booking) <> v_case.booking_status THEN
            RAISE EXCEPTION 'Ineligible booking changed: %',v_case.label;
        END IF;
        IF (SELECT status FROM payment.payments WHERE payment_id=v_payment) <> 'SUCCEEDED' THEN
            RAISE EXCEPTION 'Successful payment was lost: %',v_case.label;
        END IF;
    END LOOP;

    -- Fixed timestamps isolate filter tests and exercise the ordering tie-breaker.
    INSERT INTO payment.payments(booking_id,amount,idem_key,status,created_at)
    VALUES (v_booking,3000,'test-list-first','PENDING','2035-01-01 12:00:00+00') RETURNING payment_id INTO v_first;
    INSERT INTO payment.payments(booking_id,amount,idem_key,status,created_at)
    VALUES (v_other_booking,3000,'test-list-second','FAILED','2035-01-01 12:00:00+00') RETURNING payment_id INTO v_second;
    INSERT INTO payment.payments(booking_id,amount,idem_key,status,created_at)
    VALUES (v_booking,3000,'test-list-third','SUCCEEDED','2035-01-02 12:00:00+00') RETURNING payment_id INTO v_third;

    SELECT array_agg(payment_id ORDER BY created_at DESC,payment_id DESC) INTO v_ids
    FROM payment.get_payments(p_created_from=>'2035-01-01',p_created_to=>'2035-01-03');
    IF v_ids IS DISTINCT FROM ARRAY[v_third,v_second,v_first] THEN
        RAISE EXCEPTION 'Payment listing has missing rows or unstable ordering';
    END IF;
    SELECT array_agg(payment_id) INTO v_ids
    FROM payment.get_payments(p_created_from=>'2035-01-01',p_created_to=>'2035-01-03',p_limit=>1,p_offset=>1);
    IF v_ids IS DISTINCT FROM ARRAY[v_second] THEN
        RAISE EXCEPTION 'Payment pagination failed';
    END IF;
    SELECT array_agg(payment_id) INTO v_ids
    FROM payment.get_payments(p_booking_id=>v_booking,p_status=>'PENDING',
                              p_created_from=>'2035-01-01 12:00:00+00',p_created_to=>'2035-01-02 12:00:00+00');
    IF v_ids IS DISTINCT FROM ARRAY[v_first] THEN
        RAISE EXCEPTION 'Combined payment filters failed';
    END IF;
    SELECT array_agg(payment_id) INTO v_ids
    FROM payment.get_payments(p_created_from=>'2035-01-02 12:00:00+00',p_created_to=>'2035-01-03');
    IF v_ids IS DISTINCT FROM ARRAY[v_third] THEN
        RAISE EXCEPTION 'The lower date bound must be inclusive';
    END IF;
    SELECT array_agg(payment_id ORDER BY payment_id DESC) INTO v_ids
    FROM payment.get_payments(p_created_from=>'2035-01-01',p_created_to=>'2035-01-02 12:00:00+00');
    IF v_ids IS DISTINCT FROM ARRAY[v_second,v_first] THEN
        RAISE EXCEPTION 'The upper date bound must be exclusive';
    END IF;
    IF EXISTS (SELECT FROM payment.get_payments(p_booking_id=>2147483647)) THEN
        RAISE EXCEPTION 'Unknown booking should return an empty payment list';
    END IF;
END;
$$;

INSERT INTO test_assertions VALUES
((SELECT COUNT(*)=5 FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace
  WHERE n.nspname IN ('auth','booking','payment') AND p.prokind='f'), 'Expected payment and ban functions exist'),
((SELECT COUNT(*)=1 FROM pg_trigger WHERE NOT tgisinternal
  AND tgname='trg_confirm_booking_after_payment'), 'Payment confirmation trigger exists'),
((SELECT COUNT(*)=3 FROM pg_trigger WHERE NOT tgisinternal), 'Expected payment and ban triggers exist'),
((SELECT COUNT(*)=1 FROM payment.get_payments(p_booking_id=>1,p_status=>'SUCCEEDED',p_limit=>1)), 'Seed payment is available with filters');
INSERT INTO test_errors VALUES
($q$SELECT * FROM payment.get_payments(p_booking_id=>0)$q$, '22023'),
($q$SELECT * FROM payment.get_payments(p_limit=>0)$q$, '22023'),
($q$SELECT * FROM payment.get_payments(p_limit=>1001)$q$, '22023'),
($q$SELECT * FROM payment.get_payments(p_limit=>NULL)$q$, '22023'),
($q$SELECT * FROM payment.get_payments(p_offset=>-1)$q$, '22023'),
($q$SELECT * FROM payment.get_payments(p_offset=>NULL)$q$, '22023'),
($q$SELECT * FROM payment.get_payments(p_created_from=>'2035-01-03',p_created_to=>'2035-01-01')$q$, '22023'),
($q$SELECT * FROM payment.get_payments(p_created_from=>'2035-01-01',p_created_to=>'2035-01-01')$q$, '22023');
\ir helpers.sql
ROLLBACK;
\echo Payment filters, pagination, confirmation guards and transaction rollback: OK
