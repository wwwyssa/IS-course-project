\set ON_ERROR_STOP on
\connect sanatorium
BEGIN;
INSERT INTO auth.users (user_id, full_name, email, phone, role) VALUES
(1, 'Иванов Алексей Петрович', 'ivanov@mail.com', '+79001112233', 'OWNER'),
(2, 'Петрова Анна Сергеевна', 'petrova@vet.com', '+79002223344', 'VET'),
(3, 'Сидоров Олег Павлович', 'sidorov@staff.com', '+79003334455', 'STAFF')
ON CONFLICT (user_id) DO NOTHING;
SELECT setval(pg_get_serial_sequence('auth.users', 'user_id'), (SELECT MAX(user_id) FROM auth.users));
COMMIT;
