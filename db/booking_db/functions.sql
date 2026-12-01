-- Install unqualified objects into the shared project schema.
SET search_path = public, pg_catalog;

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
