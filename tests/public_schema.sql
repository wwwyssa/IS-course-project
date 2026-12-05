\set ON_ERROR_STOP on
\connect sanatorium
DO $$
BEGIN
    IF EXISTS (SELECT FROM pg_namespace WHERE nspname IN ('auth','booking','medical','payment')) THEN
        RAISE EXCEPTION 'Legacy project schemas still exist';
    END IF;
    IF (SELECT COUNT(*) FROM pg_tables WHERE schemaname='public' AND tablename IN (
        'users','pets','room_categories','rooms','bookings','services','booking_services',
        'pet_medical_cards','daily_reports','files','payments',
        'vet_profiles','pet_locations','pet_activity_history','feeding_records',
        'promo_codes','booking_documents','appointments'
    )) <> 18 THEN
        RAISE EXCEPTION 'Expected eighteen project tables in public';
    END IF;
    IF to_regclass('public.promo_redemptions') IS NOT NULL
       OR to_regclass('public.loyalty_transactions') IS NOT NULL THEN
        RAISE EXCEPTION 'Removed promotion/loyalty history tables still exist';
    END IF;
END;
$$;
\echo All project tables in public, no legacy project schemas: OK
