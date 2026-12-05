-- Install unqualified objects into the shared project schema.
SET search_path = public, pg_catalog;

-- Run periodically from the backend or a scheduler; no internal COMMIT.
CREATE OR REPLACE PROCEDURE expire_bookings()
LANGUAGE plpgsql
SET search_path = pg_catalog, public, pg_temp
AS $$
BEGIN
    UPDATE bookings
    SET status = 'EXPIRED'
    WHERE status = 'AWAITING_PAYMENT' AND time_pay <= clock_timestamp();
END;
$$;

CREATE OR REPLACE PROCEDURE recalculate_booking_total(p_booking_id INT)
LANGUAGE plpgsql
SET search_path = pg_catalog, public, pg_temp
AS $$
DECLARE v_booking bookings%ROWTYPE;
        v_total NUMERIC;
BEGIN
    IF p_booking_id IS NULL OR p_booking_id <= 0 THEN
        RAISE EXCEPTION 'Invalid booking ID' USING ERRCODE='22023';
    END IF;
    -- Prevent service inserts, updates and deletes while calculating the snapshot.
    LOCK TABLE booking_services IN SHARE MODE;
    SELECT * INTO v_booking FROM bookings
    WHERE booking_id=p_booking_id FOR UPDATE;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Booking % not found',p_booking_id USING ERRCODE='P0002';
    END IF;
    IF v_booking.status <> 'AWAITING_PAYMENT' OR EXISTS (
        SELECT FROM payments WHERE booking_id=p_booking_id AND status='SUCCEEDED'
    ) THEN
        RAISE EXCEPTION 'Only an unpaid booking awaiting payment can be recalculated'
            USING ERRCODE='23514';
    END IF;
    v_total := (v_booking.end_date-v_booking.start_date)*v_booking.room_price_per_day
        + COALESCE((SELECT SUM(quantity*unit_price) FROM booking_services
                    WHERE booking_id=p_booking_id),0);
    UPDATE bookings
    SET total_amount = CASE WHEN v_booking.discount_percent = 100 THEN 1.00
        ELSE round(v_total * (1 - v_booking.discount_percent / 100), 2) END
    WHERE booking_id=p_booking_id;
END;
$$;

CREATE OR REPLACE PROCEDURE check_out_booking(p_booking_id INT)
LANGUAGE plpgsql
SET search_path = pg_catalog, public, pg_temp
AS $$
DECLARE v_status VARCHAR;
BEGIN
    IF p_booking_id IS NULL OR p_booking_id <= 0 THEN
        RAISE EXCEPTION 'Invalid booking ID' USING ERRCODE='22023';
    END IF;
    SELECT status INTO v_status FROM bookings
    WHERE booking_id=p_booking_id FOR NO KEY UPDATE;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Booking % not found',p_booking_id USING ERRCODE='P0002';
    END IF;
    IF v_status <> 'CHECKED_IN' THEN
        RAISE EXCEPTION 'Only a checked-in booking can be completed' USING ERRCODE='23514';
    END IF;
    UPDATE bookings SET status='COMPLETED' WHERE booking_id=p_booking_id;
END;
$$;
