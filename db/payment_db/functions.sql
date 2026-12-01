-- Install unqualified objects into the shared project schema.
SET search_path = public, pg_catalog;

-- Optional filters; the upper date bound is exclusive. Pagination is deterministic.
CREATE OR REPLACE FUNCTION get_payments(
    p_booking_id INT DEFAULT NULL,
    p_status VARCHAR DEFAULT NULL,
    p_created_from TIMESTAMPTZ DEFAULT NULL,
    p_created_to TIMESTAMPTZ DEFAULT NULL,
    p_limit INT DEFAULT 50,
    p_offset INT DEFAULT 0
)
RETURNS SETOF payments
LANGUAGE plpgsql STABLE
SET search_path = pg_catalog, public, pg_temp
AS $$
BEGIN
    IF p_booking_id <= 0
       OR p_limit IS NULL OR p_limit < 1 OR p_limit > 1000
       OR p_offset IS NULL OR p_offset < 0
       OR p_created_from >= p_created_to THEN
        RAISE EXCEPTION 'Invalid payment filter or pagination parameters'
            USING ERRCODE = '22023';
    END IF;

    RETURN QUERY
    SELECT p.*
    FROM payments p
    WHERE (p_booking_id IS NULL OR p.booking_id = p_booking_id)
      AND (p_status IS NULL OR p.status = p_status)
      AND (p_created_from IS NULL OR p.created_at >= p_created_from)
      AND (p_created_to IS NULL OR p.created_at < p_created_to)
    ORDER BY p.created_at DESC, p.payment_id DESC
    LIMIT p_limit OFFSET p_offset;
END;
$$;

-- A provider's successful payment is retained even when its booking cannot be confirmed.
CREATE OR REPLACE FUNCTION confirm_booking_after_payment()
RETURNS TRIGGER
LANGUAGE plpgsql
SET search_path = pg_catalog, public, pg_temp
AS $$
BEGIN
    IF NEW.status <> 'SUCCEEDED' THEN
        RETURN NEW;
    END IF;
    IF TG_OP = 'UPDATE' THEN
        IF OLD.status = 'SUCCEEDED' THEN
            RETURN NEW;
        END IF;
    END IF;

    -- Check the deadline after acquiring the lock, even if waiting changed no data.
    -- NO KEY UPDATE is compatible with the FK locks of concurrent payment inserts.
    PERFORM 1 FROM bookings b
    WHERE b.booking_id = NEW.booking_id
    FOR NO KEY UPDATE;

    UPDATE bookings b
    SET status = 'CONFIRMED'
    WHERE b.booking_id = NEW.booking_id
      AND b.status = 'AWAITING_PAYMENT'
      AND b.time_pay > clock_timestamp()
      AND b.total_amount = NEW.amount
      AND NEW.currency = 'RUB'
      AND NOT owner_is_banned(b.pet_id);

    RETURN NEW;
END;
$$;

CREATE OR REPLACE TRIGGER trg_confirm_booking_after_payment
AFTER INSERT OR UPDATE OF status ON payments
FOR EACH ROW EXECUTE FUNCTION confirm_booking_after_payment();
