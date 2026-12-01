\set ON_ERROR_STOP on
\connect sanatorium
DO $$
BEGIN
    IF EXISTS (SELECT FROM pg_namespace WHERE nspname IN ('auth','booking','medical','payment')) THEN
        RAISE EXCEPTION 'Legacy project schemas still exist';
    END IF;
    IF (SELECT COUNT(*) FROM pg_tables WHERE schemaname='public' AND tablename IN (
        'users','pets','room_categories','rooms','bookings','services','booking_services',
        'pet_medical_cards','daily_reports','files','payments'
    )) <> 11 THEN
        RAISE EXCEPTION 'Expected eleven project tables in public';
    END IF;
END;
$$;
\echo All project tables in public, no legacy project schemas: OK
