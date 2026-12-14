-- Install unqualified objects into the shared project schema.
SET search_path = public, pg_catalog;

-- One pricing formula shared by booking persistence and the public quote endpoint.
CREATE OR REPLACE FUNCTION calculate_booking_amount(
    p_start DATE, p_end DATE, p_room_price NUMERIC,
    p_services_total NUMERIC, p_discount NUMERIC
)
RETURNS NUMERIC LANGUAGE plpgsql IMMUTABLE
SET search_path = pg_catalog, public, pg_temp
AS $$
DECLARE v_total NUMERIC;
BEGIN
    IF p_start IS NULL OR p_end IS NULL OR p_end <= p_start
       OR p_room_price IS NULL OR p_room_price < 0
       OR p_services_total IS NULL OR p_services_total < 0
       OR p_discount IS NULL OR p_discount < 0 OR p_discount > 100 THEN
        RAISE EXCEPTION 'Invalid booking pricing arguments' USING ERRCODE='22023';
    END IF;
    v_total := CASE WHEN p_discount = 100 THEN 1.00
        ELSE round(((p_end-p_start)*p_room_price + p_services_total) * (1-p_discount/100), 2) END;
    IF v_total > 99999999.99 THEN
        RAISE EXCEPTION 'Booking amount exceeds storage limit' USING ERRCODE='23514';
    END IF;
    RETURN v_total;
END;
$$;

-- Lock both ownership and the ban flag until the current transaction ends.
CREATE OR REPLACE FUNCTION owner_is_banned(p_pet_id INT)
RETURNS BOOLEAN LANGUAGE plpgsql
SET search_path = pg_catalog, public, pg_temp
AS $$
DECLARE v_banned BOOLEAN;
BEGIN
    SELECT u.is_banned INTO v_banned
    FROM pets p JOIN users u ON u.user_id=p.owner_id
    WHERE p.pet_id=p_pet_id FOR SHARE OF p,u;
    RETURN COALESCE(v_banned,FALSE); -- Missing pets are rejected by the FK.
END;
$$;

CREATE OR REPLACE FUNCTION validate_booking_owner_ban()
RETURNS TRIGGER LANGUAGE plpgsql
SET search_path = pg_catalog, public, pg_temp
AS $$
DECLARE v_check BOOLEAN := TRUE;
BEGIN
    IF TG_OP='UPDATE' THEN
        v_check := NEW.pet_id IS DISTINCT FROM OLD.pet_id
            OR NEW.end_date > OLD.end_date OR NEW.start_date < OLD.start_date
            OR (NEW.status IS DISTINCT FROM OLD.status
                AND NEW.status IN ('AWAITING_PAYMENT','CONFIRMED','CHECKED_IN'));
    END IF;
    IF v_check AND owner_is_banned(NEW.pet_id) THEN
        RAISE EXCEPTION 'The pet owner is banned: booking operation denied'
            USING ERRCODE='23514';
    END IF;
    RETURN NEW;
END;
$$;

CREATE OR REPLACE TRIGGER trg_validate_booking_owner_ban
BEFORE INSERT OR UPDATE ON bookings
FOR EACH ROW EXECUTE FUNCTION validate_booking_owner_ban();

CREATE OR REPLACE FUNCTION validate_service_owner_ban()
RETURNS TRIGGER LANGUAGE plpgsql
SET search_path = pg_catalog, public, pg_temp
AS $$
DECLARE v_pet_id INT;
BEGIN
    IF TG_OP='UPDATE' THEN
        IF NEW.booking_id=OLD.booking_id AND NEW.service_id=OLD.service_id
           AND NEW.quantity<=OLD.quantity THEN
            RETURN NEW;
        END IF;
    END IF;
    SELECT b.pet_id INTO v_pet_id FROM bookings b
    WHERE b.booking_id=NEW.booking_id FOR SHARE;
    IF owner_is_banned(v_pet_id) THEN
        RAISE EXCEPTION 'The pet owner is banned: new services denied'
            USING ERRCODE='23514';
    END IF;
    RETURN NEW;
END;
$$;

CREATE OR REPLACE TRIGGER trg_validate_service_owner_ban
BEFORE INSERT OR UPDATE ON booking_services
FOR EACH ROW EXECUTE FUNCTION validate_service_owner_ban();
