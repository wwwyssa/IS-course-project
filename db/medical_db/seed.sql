\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
INSERT INTO medical.pet_medical_cards (card_id, pet_id, allergies, ver_status)
VALUES (1, 1, 'Рыбный белок', 'VERIFIED') ON CONFLICT (card_id) DO NOTHING;
INSERT INTO medical.daily_reports (report_id, booking_id, staff_id, act_status, report_text, report_date)
VALUES (1, 1, 3, 'Хорошее', 'Питомец поел сухой корм, поиграл с мячиком.', '2026-06-02')
ON CONFLICT (report_id) DO NOTHING;
-- Metadata fixtures only. These examples do not upload objects to SeaweedFS.
INSERT INTO medical.files (file_id, card_id, report_id, type, s3_object_key, original_name) VALUES
(1, NULL, 1, 'image/jpeg', 'reports/2026/06/barsik_1.jpg', 'barsik_1.jpg'),
(2, 1, NULL, 'application/pdf', 'medical-cards/1/passport.pdf', 'passport.pdf')
ON CONFLICT (file_id) DO NOTHING;
SELECT setval(pg_get_serial_sequence('medical.pet_medical_cards','card_id'), (SELECT MAX(card_id) FROM medical.pet_medical_cards));
SELECT setval(pg_get_serial_sequence('medical.daily_reports','report_id'), (SELECT MAX(report_id) FROM medical.daily_reports));
SELECT setval(pg_get_serial_sequence('medical.files','file_id'), (SELECT MAX(file_id) FROM medical.files));
COMMIT;
