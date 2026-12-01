-- Install unqualified objects into the shared project schema.
SET search_path = public, pg_catalog;

-- Metadata only; object storage access is handled by the backend.
CREATE OR REPLACE FUNCTION get_pet_files(p_pet_id INT)
RETURNS SETOF files
LANGUAGE plpgsql STABLE
SET search_path = pg_catalog, public, pg_temp
AS $$
BEGIN
    IF p_pet_id IS NULL OR p_pet_id <= 0 THEN
        RAISE EXCEPTION 'Invalid pet ID' USING ERRCODE='22023';
    END IF;
    RETURN QUERY
    SELECT matched.* FROM (
        SELECT f.* FROM files f
        JOIN pet_medical_cards c ON c.card_id=f.card_id
        WHERE c.pet_id=p_pet_id
        UNION ALL
        SELECT f.* FROM files f
        JOIN daily_reports r ON r.report_id=f.report_id
        JOIN bookings b ON b.booking_id=r.booking_id
        WHERE b.pet_id=p_pet_id
    ) matched
    ORDER BY matched.created_at DESC,matched.file_id DESC;
END;
$$;

CREATE OR REPLACE FUNCTION get_pending_medical_cards()
RETURNS TABLE (
    card_id INT,
    pet_id INT,
    pet_name VARCHAR,
    species VARCHAR,
    owner_id INT,
    owner_name VARCHAR,
    allergies TEXT,
    ver_status VARCHAR
)
LANGUAGE sql STABLE
SET search_path = pg_catalog, public, pg_temp
AS $$
    SELECT c.card_id,c.pet_id,p.name,p.species,u.user_id,u.full_name,c.allergies,c.ver_status
    FROM pet_medical_cards c
    JOIN pets p ON p.pet_id=c.pet_id
    JOIN users u ON u.user_id=p.owner_id
    WHERE c.ver_status='PENDING'
    ORDER BY c.card_id;
$$;

-- One document per pet; missing medical records are represented explicitly.
CREATE OR REPLACE FUNCTION get_pet_medical_history(p_pet_id INT)
RETURNS JSONB
LANGUAGE plpgsql STABLE
SET search_path = pg_catalog, public, pg_temp
AS $$
DECLARE v_history JSONB;
BEGIN
    IF p_pet_id IS NULL OR p_pet_id <= 0 THEN
        RAISE EXCEPTION 'Invalid pet ID' USING ERRCODE='22023';
    END IF;
    SELECT jsonb_build_object(
        'pet',to_jsonb(p),
        'medical_card',(SELECT to_jsonb(c) FROM pet_medical_cards c WHERE c.pet_id=p.pet_id),
        'reports',COALESCE((
            SELECT jsonb_agg(to_jsonb(r)||jsonb_build_object('staff_name',u.full_name)
                             ORDER BY r.report_date DESC,r.created_at DESC,r.report_id DESC)
            FROM daily_reports r
            JOIN bookings b ON b.booking_id=r.booking_id
            JOIN users u ON u.user_id=r.staff_id
            WHERE b.pet_id=p.pet_id
        ),'[]'::JSONB),
        'files',COALESCE((
            SELECT jsonb_agg(to_jsonb(f) ORDER BY f.created_at DESC,f.file_id DESC)
            FROM get_pet_files(p.pet_id) f
        ),'[]'::JSONB)
    ) INTO v_history
    FROM pets p WHERE p.pet_id=p_pet_id;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Pet % not found',p_pet_id USING ERRCODE='P0002';
    END IF;
    RETURN v_history;
END;
$$;
