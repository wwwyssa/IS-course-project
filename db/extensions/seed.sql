\set ON_ERROR_STOP on
\connect sanatorium
SET search_path = public, pg_catalog;
BEGIN;
INSERT INTO pet_locations(name) VALUES
    ('Номер'), ('Зона прогулок'), ('Место кормления'),
    ('Кабинет ветеринара'), ('Процедурный кабинет'), ('Игровая зона')
ON CONFLICT (name) DO NOTHING;
INSERT INTO vet_profiles(user_id, specialization, experience_years, biography)
VALUES (2, 'Терапия домашних животных', 5, 'Осмотры и сопровождение питомцев во время проживания.')
ON CONFLICT (user_id) DO NOTHING;
COMMIT;
