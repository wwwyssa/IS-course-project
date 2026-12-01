\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
SET LOCAL search_path = pg_catalog, public, pg_temp;
CREATE TEMP TABLE test_assertions(passed BOOLEAN,description TEXT);
CREATE TEMP TABLE test_errors(statement TEXT,expected_state TEXT);
INSERT INTO test_assertions VALUES
((SELECT COUNT(*)=2 FROM get_pet_files(1)),'Both card and report files returned'),
((get_pet_medical_history(1)->'medical_card'->>'ver_status')='VERIFIED','Card status in history'),
((get_pet_medical_history(1)->'reports'->0->>'staff_name')=(SELECT full_name FROM users WHERE user_id=3),'Report author in history'),
((SELECT COUNT(*)=0 FROM get_pending_medical_cards()),'Verified cards excluded');

INSERT INTO pet_medical_cards(card_id,pet_id,allergies)
VALUES (2000000000,2,'test allergy');
INSERT INTO bookings(booking_id,pet_id,room_id,start_date,end_date,room_price_per_day,total_amount) VALUES
(2000000000,1,2,'2097-01-01','2097-01-03',3500,7000),
(2000000001,2,2,'2097-02-01','2097-02-03',3500,7000);
INSERT INTO daily_reports(report_id,booking_id,staff_id,act_status,report_text,report_date,created_at) VALUES
(2000000000,2000000000,3,'OK','Second stay','2030-01-01','2030-01-01 12:00:00+00'),
(2000000001,2000000001,3,'OK','Other pet','2030-01-01','2030-01-01 12:00:00+00');
INSERT INTO files(file_id,card_id,report_id,type,s3_object_key,created_at) VALUES
(2000000000,NULL,2000000000,'image/jpeg','test/history-a','2030-01-01 12:00:00+00'),
(2000000001,NULL,2000000000,'image/jpeg','test/history-b','2030-01-01 12:00:00+00'),
(2000000002,2000000000,NULL,'application/pdf','test/other-card','2030-01-01 12:00:00+00'),
(2000000003,NULL,2000000001,'image/jpeg','test/other-report','2030-01-01 12:00:00+00');
INSERT INTO pets(pet_id,owner_id,name,species) VALUES (2000000000,1,'No records','Cat');
INSERT INTO test_assertions VALUES
((SELECT COUNT(*)=4 FROM get_pet_files(1)),'Files across all stays without other pet files'),
((SELECT COUNT(*)=2 FROM get_pet_files(2)),'Other pet has its own card and report files'),
((SELECT array_agg(file_id ORDER BY file_id) = ARRAY[1,2,2000000000,2000000001] FROM get_pet_files(1)),'Correct file identities without duplicates'),
((SELECT COUNT(*)=1 FROM get_pending_medical_cards() WHERE pet_id=2 AND owner_id=1 AND allergies='test allergy'),'Pending card includes pet and owner data'),
((get_pet_medical_history(1)->'reports'->0->>'report_id')='2000000000','Reports newest first across stays'),
((get_pet_medical_history(1)->'files'->0->>'file_id')='2000000001','File ordering uses ID for equal timestamps'),
(jsonb_array_length(get_pet_medical_history(1)->'reports')=2,'History includes all stays without other pets'),
(jsonb_array_length(get_pet_medical_history(1)->'files')=4,'History includes all attachments'),
((get_pet_medical_history(2000000000)->'medical_card')='null'::JSONB,'No card is represented as JSON null'),
((get_pet_medical_history(2000000000)->'reports')='[]'::JSONB,'No reports is represented as an empty array'),
((get_pet_medical_history(2000000000)->'files')='[]'::JSONB,'No files is represented as an empty array'),
((SELECT COUNT(*)=0 FROM get_pet_files(2147483647)),'Unknown pet file list is empty');
UPDATE pet_medical_cards SET ver_status='REJECTED' WHERE pet_id=2;
INSERT INTO test_assertions VALUES
((SELECT COUNT(*)=0 FROM get_pending_medical_cards()),'Rejected cards excluded');
UPDATE pet_medical_cards SET ver_status='PENDING' WHERE pet_id=2;
UPDATE users SET is_banned=TRUE WHERE user_id=1;
INSERT INTO test_assertions VALUES
((SELECT COUNT(*)=1 FROM get_pending_medical_cards()),'Owner ban does not hide cards from medical staff'),
((SELECT COUNT(*)=4 FROM get_pet_files(1)),'Owner ban does not hide file metadata'),
(jsonb_array_length(get_pet_medical_history(1)->'reports')=2,'Owner ban does not hide medical history'),
((SELECT COUNT(*)=3 FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.prokind='f' AND p.proname IN ('get_pet_files','get_pending_medical_cards','get_pet_medical_history')),'Three medical functions installed');
INSERT INTO test_errors VALUES
($q$SELECT * FROM get_pet_files(NULL)$q$,'22023'),
($q$SELECT * FROM get_pet_files(0)$q$,'22023'),
($q$SELECT * FROM get_pet_files(-1)$q$,'22023'),
($q$SELECT get_pet_medical_history(NULL)$q$,'22023'),
($q$SELECT get_pet_medical_history(0)$q$,'22023'),
($q$SELECT get_pet_medical_history(-1)$q$,'22023'),
($q$SELECT get_pet_medical_history(2147483647)$q$,'P0002');
\ir helpers.sql
ROLLBACK;
\echo Medical files, pending cards, history, pet isolation and validation: OK
