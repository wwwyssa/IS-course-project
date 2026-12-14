# Структура базы данных санатория

Текущая модель: **одна БД `sanatorium`, одна пользовательская схема `public`, 18 таблиц, 110 полей и 22 внешних ключа**.
Каталоги SQL `auth_db`, `booking_db`, `medical_db`, `payment_db` — группы файлов, а не отдельные БД или схемы. Системные схемы PostgreSQL не относятся к модели проекта.

## Создание структуры и заполнение

`db/init.sql` удаляет существующую `sanatorium` со всеми данными и создаёт структуру заново. После него все 18 таблиц пустые. Миграция или перенос старых кормлений не выполняются.
Данные загружаются **отдельным** файлом `db/seed.sql`. В него входят пользователи, питомцы, каталог, демонстрационная бронь и оплата, медкарта, отчёт, метаданные файлов, карточка ветеринара и шесть мест. Повторный запуск заполнения не дублирует строки.

```powershell
docker compose exec -T postgres psql -X -v ON_ERROR_STOP=1 -U sanatorium_admin -d postgres -f /workspace/db/init.sql
docker compose exec -T postgres psql -X -v ON_ERROR_STOP=1 -U sanatorium_admin -d sanatorium -f /workspace/db/seed.sql
```

При первом запуске контейнера `db/docker-init.sh` вызывает только `db/init.sql`. Автоматического заполнения нет. `db/create.sql` создаёт структуру для пустой БД; `db/drop.sql` удаляет БД. `db/indexes.sql` подключает индексы исходных таблиц; индексы расширения создаются в `db/extensions/schema.sql`. Старые миграции не входят в цепочку текущего `init.sql`.

## Как читать описание

PK — первичный ключ, UQ — уникальность, FK — внешний ключ, CHECK — проверка. PK всегда уникален и NOT NULL. `SERIAL` — INT со значением из последовательности, а не отдельный SQL-тип. Значение по умолчанию не заменяет NOT NULL: явный NULL проверяется отдельно.
В колонке «Ограничения» CHECK N ссылается на проверку под этой же таблицей. Составные ограничения перечисляют все участвующие поля. Все ограничения ниже взяты из созданной PostgreSQL-структуры; неявное действие FK при обновлении — ON UPDATE NO ACTION.
NUMERIC хранит точные десятичные значения, суммы проекта выражены в RUB. TIMESTAMPTZ хранит момент времени; отображение зависит от часового пояса сеанса. Для nullable-полей CHECK не запрещает NULL, если отдельно нет NOT NULL.

## Таблицы

### 1. `users` — Пользователи

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `user_id` | `SERIAL` | Идентификатор пользователя | Нет | `Из последовательности` | PK (user_id) |
| `full_name` | `VARCHAR(255)` | ФИО | Нет | `Нет; задаётся явно` | CHECK 2 |
| `email` | `VARCHAR(255)` | Электронная почта | Нет | `Нет; задаётся явно` | CHECK 1; UQ (email) |
| `phone` | `VARCHAR(50)` | Контактный телефон | Нет | `Нет; задаётся явно` | CHECK 3; UQ (phone) |
| `role` | `VARCHAR(50)` | Роль пользователя | Нет | `Нет; задаётся явно` | CHECK 4 |
| `is_banned` | `BOOLEAN` | Признак блокировки владельца | Нет | `false` | Дополнительных нет |
| `telegram_id` | `BIGINT` | Постоянный ID пользователя Telegram для входа | Да | `NULL` | UQ (telegram_id); CHECK 5 |

1. `CHECK (btrim(email) <> '')`
2. `CHECK (btrim(full_name) <> '')`
3. `CHECK (btrim(phone) <> '')`
4. `CHECK (role = ANY (ARRAY['OWNER', 'VET', 'STAFF', 'ADMIN']))`
5. `CHECK (telegram_id > 0)`


Вход — через Telegram. Backend проверяет подтверждение Telegram и ищет пользователя по уникальному telegram_id; username не используется как ключ. NULL оставлен для демонстрационных/ещё не привязанных профилей. Для нового пользователя после входа нужны обязательные контактные поля email и phone, если они ещё не заполнены. Роли OWNER, VET, STAFF, ADMIN назначает сервер; доступ всех модулей к таблицам не отменяет проверок прав пользователя. Пароли в этой таблице не хранятся.

### 2. `pets` — Питомцы

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `pet_id` | `SERIAL` | Идентификатор питомца | Нет | `Из последовательности` | PK (pet_id) |
| `owner_id` | `INTEGER` | Владелец питомца | Нет | `Нет; задаётся явно` | FK (owner_id) → users (user_id) |
| `name` | `VARCHAR(100)` | Кличка | Нет | `Нет; задаётся явно` | CHECK 2 |
| `species` | `VARCHAR(50)` | Вид животного | Нет | `Нет; задаётся явно` | CHECK 3 |
| `breed` | `VARCHAR(100)` | Порода | Да | `NULL` | Дополнительных нет |
| `gender` | `VARCHAR(8)` | Пол | Да | `NULL` | CHECK 1 |
| `characteristics` | `TEXT` | Особенности питомца | Да | `NULL` | Дополнительных нет |
| `birthday` | `DATE` | Дата рождения; возраст вычисляется из неё | Да | `NULL` | Дополнительных нет |

1. `CHECK (gender = ANY (ARRAY['Male', 'Female']))`
2. `CHECK (btrim(name) <> '')`
3. `CHECK (btrim(species) <> '')`

- `FOREIGN KEY (owner_id) REFERENCES users(user_id) ON DELETE RESTRICT`

Владелец определяется единственной ссылкой owner_id; доверенные лица исключены. Отдельных полей веса и хронических заболеваний нет: подробные медицинские сведения размещаются в файлах карты.

### 3. `room_categories` — Категории номеров

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `category_id` | `SERIAL` | Идентификатор категории | Нет | `Из последовательности` | PK (category_id) |
| `name` | `VARCHAR(100)` | Название категории размещения | Нет | `Нет; задаётся явно` | Дополнительных нет |
| `price_per_day` | `NUMERIC(10,2)` | Текущая стоимость суток в RUB | Нет | `Нет; задаётся явно` | CHECK 1 |

1. `CHECK (price_per_day >= 0)`


### 4. `rooms` — Номера

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `room_id` | `SERIAL` | Идентификатор номера | Нет | `Из последовательности` | PK (room_id) |
| `category_id` | `INTEGER` | Категория размещения | Нет | `Нет; задаётся явно` | FK (category_id) → room_categories (category_id) |
| `room_number` | `VARCHAR(20)` | Уникальный номер/обозначение комнаты | Нет | `Нет; задаётся явно` | UQ (room_number) |
| `is_available` | `BOOLEAN` | Эксплуатационная доступность, а не занятость на даты | Нет | `true` | Дополнительных нет |

- `FOREIGN KEY (category_id) REFERENCES room_categories(category_id) ON DELETE RESTRICT`

is_available означает пригодность номера к эксплуатации. Свободные даты определяются по бронированиям. Ограничения категорий по виду животного в текущей модели нет.

### 5. `bookings` — Бронирования

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `booking_id` | `SERIAL` | Идентификатор брони | Нет | `Из последовательности` | PK (booking_id) |
| `pet_id` | `INTEGER` | Питомец | Нет | `Нет; задаётся явно` | FK (pet_id) → pets (pet_id) |
| `room_id` | `INTEGER` | Выбранный номер | Нет | `Нет; задаётся явно` | FK (room_id) → rooms (room_id); EXCLUDE (см. ниже) |
| `start_date` | `DATE` | Дата заезда | Нет | `Нет; задаётся явно` | CHECK 4 |
| `end_date` | `DATE` | Дата выезда, не включается в период проживания | Нет | `Нет; задаётся явно` | CHECK 4 |
| `status` | `VARCHAR(50)` | Статус брони | Нет | `'AWAITING_PAYMENT'` | CHECK 2 |
| `room_price_per_day` | `NUMERIC(10,2)` | Снимок цены суток в RUB | Нет | `Нет; задаётся явно` | CHECK 1 |
| `total_amount` | `NUMERIC(10,2)` | Сохранённая стоимость проживания и услуг в RUB | Нет | `0` | CHECK 3 |
| `time_pay` | `TIMESTAMPTZ` | Крайний срок оплаты | Нет | `(clock_timestamp() + '00:30:00'::interval)` | Дополнительных нет |
| `discount_percent` | `NUMERIC(5,2)` | Снимок процента скидки на полную стоимость брони | Нет | `0` | CHECK 5 |

1. `CHECK (room_price_per_day >= 0)`
2. `CHECK (status = ANY (ARRAY['AWAITING_PAYMENT', 'CONFIRMED', 'CHECKED_IN', 'COMPLETED', 'CANCELLED', 'EXPIRED']))`
3. `CHECK (total_amount >= 0)`
4. `CHECK (end_date > start_date)`
5. `CHECK (discount_percent >= 0 AND discount_percent <= 100)`

- `FOREIGN KEY (pet_id) REFERENCES pets(pet_id) ON DELETE RESTRICT`
- `FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE RESTRICT`
- `EXCLUDE USING gist (room_id WITH =, daterange(start_date, end_date, '[)') WITH &&) WHERE (status = ANY (ARRAY['AWAITING_PAYMENT', 'CONFIRMED', 'CHECKED_IN']))`

Период проживания — [start_date, end_date). EXCLUDE запрещает пересечение активных броней одного номера даже при конкурентных запросах. Снимок цены сохраняется отдельно от текущей цены каталога. total_amount пересчитывается явно процедурой с учётом discount_percent. Скидка действует на проживание и все услуги; при 100% итоговая сумма равна 1 RUB, в остальных случаях округляется до копеек. Поле не является автоматически вычисляемым. Процент — снимок, поэтому изменение промокода не меняет старую бронь. time_pay — срок оплаты, а не paid_at. модуля Booking оформляет продление как отдельную неоплаченную бронь на дополнительные дни; исходная оплаченная бронь не изменяется.

### 6. `services` — Услуги

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `service_id` | `SERIAL` | Идентификатор услуги | Нет | `Из последовательности` | PK (service_id) |
| `name` | `VARCHAR(150)` | Название услуги | Нет | `Нет; задаётся явно` | Дополнительных нет |
| `price` | `NUMERIC(10,2)` | Текущая цена услуги в RUB | Нет | `Нет; задаётся явно` | CHECK 1 |

1. `CHECK (price >= 0)`


### 7. `booking_services` — Услуги бронирования

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `booking_service_id` | `SERIAL` | Идентификатор строки услуги бронирования | Нет | `Из последовательности` | PK (booking_service_id) |
| `booking_id` | `INTEGER` | Бронь, в которую включена услуга | Нет | `Нет; задаётся явно` | FK (booking_id) → bookings (booking_id); UQ (booking_id, service_id) |
| `service_id` | `INTEGER` | Услуга из каталога | Нет | `Нет; задаётся явно` | UQ (booking_id, service_id); FK (service_id) → services (service_id) |
| `quantity` | `INTEGER` | Количество единиц услуги | Нет | `1` | CHECK 1 |
| `unit_price` | `NUMERIC(10,2)` | Снимок цены одной единицы в RUB | Нет | `Нет; задаётся явно` | CHECK 2 |

1. `CHECK (quantity > 0)`
2. `CHECK (unit_price >= 0)`

- `FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE`
- `FOREIGN KEY (service_id) REFERENCES services(service_id) ON DELETE RESTRICT`

Первичный ключ — автоматически формируемый booking_service_id. Составное UNIQUE (booking_id, service_id) не допускает повтор одной услуги в одной брони. Удаление брони удаляет её заказанные услуги (CASCADE). Изменение цены каталога не меняет unit_price. В seed.sql новый ID не задаётся: его выдаёт последовательность, а повторный запуск заполнения проверяет конфликт по уникальной паре.

### 8. `pet_medical_cards` — Медицинские карты

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `card_id` | `SERIAL` | Идентификатор карты | Нет | `Из последовательности` | PK (card_id) |
| `pet_id` | `INTEGER` | Питомец, для которого заведена карта | Нет | `Нет; задаётся явно` | FK (pet_id) → pets (pet_id); UQ (pet_id) |
| `allergies` | `TEXT` | Сведения об аллергиях | Да | `NULL` | Дополнительных нет |
| `ver_status` | `VARCHAR(50)` | Статус проверки карты | Нет | `'PENDING'` | CHECK 1 |

1. `CHECK (ver_status = ANY (ARRAY['PENDING', 'VERIFIED', 'REJECTED']))`

- `FOREIGN KEY (pet_id) REFERENCES pets(pet_id) ON DELETE RESTRICT`

Один питомец имеет не более одной карты. Планы питания, согласования, заключения и назначения размещаются в DOCX-файлах, привязанных через files.card_id. Персонал редактирует файл на своём устройстве и загружает готовую версию. MIME-тип DOCX: application/vnd.openxmlformats-officedocument.wordprocessingml.document. Для фото и видео отчётов сохраняются их собственные MIME-типы.

### 9. `daily_reports` — Ежедневные отчёты

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `report_id` | `SERIAL` | Идентификатор отчёта | Нет | `Из последовательности` | PK (report_id) |
| `booking_id` | `INTEGER` | Проживание, к которому относится отчёт | Нет | `Нет; задаётся явно` | FK (booking_id) → bookings (booking_id) |
| `staff_id` | `INTEGER` | Автор отчёта | Нет | `Нет; задаётся явно` | FK (staff_id) → users (user_id) |
| `act_status` | `VARCHAR(100)` | Текстовое обозначение состояния/активности питомца | Нет | `Нет; задаётся явно` | Дополнительных нет |
| `report_text` | `TEXT` | Подробный текст отчёта | Да | `NULL` | Дополнительных нет |
| `report_date` | `DATE` | Дата, за которую составлен отчёт | Нет | `CURRENT_DATE` | Дополнительных нет |
| `created_at` | `TIMESTAMPTZ` | Момент сохранения отчёта | Нет | `clock_timestamp()` | Дополнительных нет |

- `FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE RESTRICT`
- `FOREIGN KEY (staff_id) REFERENCES users(user_id) ON DELETE RESTRICT`

### 10. `files` — Файлы медкарт и отчётов

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `file_id` | `SERIAL` | Идентификатор метаданных файла | Нет | `Из последовательности` | PK (file_id) |
| `card_id` | `INTEGER` | Медкарта-владелец файла; альтернатива report_id | Да | `NULL` | CHECK 1; FK (card_id) → pet_medical_cards (card_id) |
| `report_id` | `INTEGER` | Отчёт-владелец файла; альтернатива card_id | Да | `NULL` | CHECK 1; FK (report_id) → daily_reports (report_id) |
| `type` | `VARCHAR(150)` | MIME-тип объекта | Нет | `Нет; задаётся явно` | CHECK 5 |
| `bucket` | `VARCHAR(128)` | Имя bucket в SeaweedFS/S3 | Нет | `'sanatorium-private'` | CHECK 2; UQ (bucket, s3_object_key) |
| `s3_object_key` | `TEXT` | Ключ объекта внутри bucket | Нет | `Нет; задаётся явно` | CHECK 3; UQ (bucket, s3_object_key) |
| `original_name` | `TEXT` | Исходное имя загруженного файла | Да | `NULL` | Дополнительных нет |
| `size_bytes` | `BIGINT` | Размер объекта в байтах | Да | `NULL` | CHECK 4 |
| `created_at` | `TIMESTAMPTZ` | Момент сохранения метаданных | Нет | `clock_timestamp()` | Дополнительных нет |

1. `CHECK ((card_id IS NOT NULL) <> (report_id IS NOT NULL))`
2. `CHECK (btrim(bucket) <> '')`
3. `CHECK (btrim(s3_object_key) <> '')`
4. `CHECK (size_bytes >= 0)`
5. `CHECK (btrim(type) <> '')`

- `FOREIGN KEY (card_id) REFERENCES pet_medical_cards(card_id) ON DELETE CASCADE`
- `FOREIGN KEY (report_id) REFERENCES daily_reports(report_id) ON DELETE CASCADE`

CHECK требует ровно одного владельца: card_id XOR report_id. Удаление владельца удаляет метаданные файла (CASCADE), но не удаляет объект SeaweedFS. Поле type содержит MIME-тип, а не бизнес-вид документа.

### 11. `payments` — Попытки оплаты

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `payment_id` | `SERIAL` | Идентификатор платёжной попытки | Нет | `Из последовательности` | PK (payment_id) |
| `booking_id` | `INTEGER` | Оплачиваемая бронь | Нет | `Нет; задаётся явно` | FK (booking_id) → bookings (booking_id) |
| `amount` | `NUMERIC(10,2)` | Сумма попытки оплаты | Нет | `Нет; задаётся явно` | CHECK 1 |
| `currency` | `CHAR(3)` | Трёхбуквенный код валюты | Нет | `'RUB'` | CHECK 2 |
| `status` | `VARCHAR(50)` | Состояние платёжной попытки | Нет | `'CREATING'` | CHECK 4 |
| `idem_key` | `VARCHAR(255)` | Ключ идемпотентности создания попытки | Нет | `Нет; задаётся явно` | CHECK 3; UQ (idem_key) |
| `provider_payment_id` | `VARCHAR(255)` | Идентификатор у mock/внешнего провайдера | Да | `NULL` | UQ (provider_payment_id) |
| `created_at` | `TIMESTAMPTZ` | Момент создания попытки | Нет | `clock_timestamp()` | Дополнительных нет |
| `paid_at` | `TIMESTAMPTZ` | Момент успешной оплаты, если она состоялась | Да | `NULL` | Дополнительных нет |

1. `CHECK (amount > 0)`
2. `CHECK (currency ~ '^[A-Z]{3}$')`
3. `CHECK (btrim(idem_key) <> '')`
4. `CHECK (status = ANY (ARRAY['CREATING', 'PENDING', 'CANCEL_REQUESTED', 'SUCCEEDED', 'FAILED', 'CANCELLED']))`

- `FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE RESTRICT`

Одна строка — одна попытка. idem_key и provider_payment_id уникальны; последний необязателен. Составной уникальный индекс (payment_id, booking_id) поддерживает FK документов. Mock заменяет провайдера; успешность его результата проверяется до записи. Триггер подтверждает бронь при выполнении условий, описанных ниже.

### 12. `vet_profiles` — Карточки ветеринаров

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `user_id` | `INTEGER` | Пользователь, которому принадлежит карточка | Нет | `Нет; задаётся явно` | PK (user_id); FK (user_id) → users (user_id) |
| `specialization` | `TEXT` | Специализация | Нет | `Нет; задаётся явно` | CHECK 3 |
| `experience_years` | `INTEGER` | Стаж в полных годах | Нет | `0` | CHECK 1 |
| `biography` | `TEXT` | Биография/описание специалиста | Да | `NULL` | Дополнительных нет |
| `rating` | `NUMERIC(3,2)` | Готовое значение рейтинга | Да | `NULL` | CHECK 2 |
| `is_active` | `BOOLEAN` | Публикация/доступность карточки в каталоге | Нет | `true` | Дополнительных нет |

1. `CHECK (experience_years >= 0)`
2. `CHECK (rating >= 0 AND rating <= 5)`
3. `CHECK (btrim(specialization) <> '')`

- `FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE RESTRICT`

ID карточки совпадает с users.user_id. Роль VET проверяет сервис: отдельного FK по роли нет. Рейтинг задаётся готовым значением; отзывов нет. Записи к специалисту хранятся в appointments.

### 13. `pet_locations` — Места пребывания

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `location_id` | `SERIAL` | Идентификатор места | Нет | `Из последовательности` | PK (location_id) |
| `name` | `VARCHAR(150)` | Уникальное название места; используется для поиска наряду с ID | Нет | `Нет; задаётся явно` | CHECK 1; UQ (name) |

1. `CHECK (btrim(name) <> '')`


Только location_id и уникальное непустое name. Код и is_active удалены. Имя сравнивается как обычный VARCHAR: уникальность регистрозависимая. В события сохраняется ID; ввод по имени разрешается сервисом в этот ID. seed.sql добавляет: Номер, Зона прогулок, Место кормления, Кабинет ветеринара, Процедурный кабинет, Игровая зона.

### 14. `pet_activity_history` — История событий

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `activity_id` | `SERIAL` | Идентификатор события | Нет | `Из последовательности` | PK (activity_id) |
| `booking_id` | `INTEGER` | Проживание; питомец определяется через bookings.pet_id | Нет | `Нет; задаётся явно` | FK (booking_id) → bookings (booking_id) |
| `location_id` | `INTEGER` | Место из справочника | Нет | `Нет; задаётся явно` | FK (location_id) → pet_locations (location_id) |
| `recorded_by` | `INTEGER` | Пользователь, вручную внёсший запись | Нет | `Нет; задаётся явно` | FK (recorded_by) → users (user_id) |
| `activity_type` | `VARCHAR(30)` | Вид фактически произошедшего события | Нет | `Нет; задаётся явно` | CHECK 1 |
| `occurred_at` | `TIMESTAMPTZ` | Фактическое время события | Нет | `Нет; задаётся явно` | Дополнительных нет |
| `notes` | `TEXT` | Комментарий к общему событию | Да | `NULL` | Дополнительных нет |
| `created_at` | `TIMESTAMPTZ` | Время внесения записи в систему | Нет | `clock_timestamp()` | Дополнительных нет |

1. `CHECK (activity_type = ANY (ARRAY['IN_ROOM', 'WALK', 'FEEDING', 'VET_VISIT', 'PROCEDURE', 'PLAY', 'OTHER']))`

- `FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE RESTRICT`
- `FOREIGN KEY (location_id) REFERENCES pet_locations(location_id) ON DELETE RESTRICT`
- `FOREIGN KEY (recorded_by) REFERENCES users(user_id) ON DELETE RESTRICT`

Персонал вручную фиксирует факты: прогулка, кормление, процедура и т. п. occurred_at и created_at имеют разный смысл. GPS и будущего расписания здесь нет. Права автора и соответствие времени периоду проживания проверяет сервис.

### 15. `feeding_records` — Кормления

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `activity_id` | `INTEGER` | Ссылка на событие кормления; одновременно идентификатор деталей | Нет | `Нет; задаётся явно` | FK (activity_id) → pet_activity_history (activity_id); PK (activity_id) |
| `food_description` | `TEXT` | Описание корма и все дополнительные сведения о кормлении | Нет | `Нет; задаётся явно` | CHECK 1 |
| `grams` | `NUMERIC(10,2)` | Размер порции в граммах | Нет | `Нет; задаётся явно` | CHECK 2 |

1. `CHECK (btrim(food_description) <> '')`
2. `CHECK (grams > 0)`

- `FOREIGN KEY (activity_id) REFERENCES pet_activity_history(activity_id) ON DELETE RESTRICT`

Только activity_id, food_description и grams. Питомец, бронь, место, время и автор берутся из события. grams — размер порции; все дополнительные наблюдения записываются в food_description. Простой FK проверяет существование события; его тип FEEDING проверяет бизнес-сервис. Дублирующий activity_type и составной UQ родителя удалены.

### 16. `promo_codes` — Промокоды

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `promo_id` | `SERIAL` | Идентификатор промокода | Нет | `Из последовательности` | PK (promo_id) |
| `code` | `VARCHAR(100)` | Код, вводимый пользователем | Нет | `Нет; задаётся явно` | CHECK 1; UQ (code) |
| `discount_percent` | `NUMERIC(5,2)` | Процент скидки; допускаются дробные проценты | Нет | `Нет; задаётся явно` | CHECK 2 |
| `is_active` | `BOOLEAN` | Можно ли использовать промокод | Нет | `true` | Дополнительных нет |

1. `CHECK (code = upper(btrim(code)) AND code <> '')`
2. `CHECK (discount_percent > 0 AND discount_percent <= 100)`


Только процентные скидки (0 < discount_percent ≤ 100), без срока действия и фиксированных сумм. Доступность задаётся is_active. Таблицы применения промокодов и бонусных операций удалены; бонусов в модели нет. Бизнес-сервис проверяет is_active, копирует discount_percent в бронь и вызывает recalculate_booking_total в одной транзакции. модуля Booking проверяет активность кода и права, сохраняет снимок процента и вызывает SQL-процедуру. Отдельная история применений не создаётся.

### 17. `booking_documents` — Договоры, акты и чеки

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `document_id` | `SERIAL` | Идентификатор документа | Нет | `Из последовательности` | PK (document_id) |
| `booking_id` | `INTEGER` | Бронь, к которой относится документ | Нет | `Нет; задаётся явно` | FK (booking_id) → bookings (booking_id); FK (payment_id, booking_id) → payments (payment_id, booking_id) |
| `payment_id` | `INTEGER` | Связанная платёжная попытка; обязательна для чека | Да | `NULL` | CHECK 2; FK (payment_id, booking_id) → payments (payment_id, booking_id) |
| `document_type` | `VARCHAR(10)` | Тип: договор, акт или чек | Нет | `Нет; задаётся явно` | CHECK 2; CHECK 4; UQ (document_type, document_number) |
| `document_number` | `VARCHAR(100)` | Номер документа в пределах его типа | Нет | `Нет; задаётся явно` | CHECK 3; UQ (document_type, document_number) |
| `issued_at` | `TIMESTAMPTZ` | Момент выдачи документа | Нет | `clock_timestamp()` | Дополнительных нет |
| `mime_type` | `VARCHAR(150)` | MIME-тип файла | Нет | `'application/pdf'` | CHECK 5 |
| `bucket` | `VARCHAR(128)` | Bucket SeaweedFS/S3 | Нет | `'sanatorium-private'` | CHECK 1; UQ (bucket, s3_object_key) |
| `s3_object_key` | `TEXT` | Ключ объекта внутри bucket | Нет | `Нет; задаётся явно` | UQ (bucket, s3_object_key); CHECK 6 |
| `original_name` | `TEXT` | Исходное имя файла | Да | `NULL` | Дополнительных нет |
| `size_bytes` | `BIGINT` | Размер файла в байтах | Да | `NULL` | CHECK 7 |
| `created_at` | `TIMESTAMPTZ` | Момент сохранения метаданных | Нет | `clock_timestamp()` | Дополнительных нет |

1. `CHECK (btrim(bucket) <> '')`
2. `CHECK (document_type <> 'RECEIPT' OR payment_id IS NOT NULL)`
3. `CHECK (btrim(document_number) <> '')`
4. `CHECK (document_type = ANY (ARRAY['CONTRACT', 'ACT', 'RECEIPT']))`
5. `CHECK (btrim(mime_type) <> '')`
6. `CHECK (btrim(s3_object_key) <> '')`
7. `CHECK (size_bytes >= 0)`

- `FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE RESTRICT`
- `FOREIGN KEY (payment_id, booking_id) REFERENCES payments(payment_id, booking_id) ON DELETE RESTRICT`

В PostgreSQL находятся только метаданные. Составной FK гарантирует принадлежность оплаты той же брони. Для RECEIPT payment_id обязателен, для CONTRACT/ACT необязателен. При NULL payment_id составной FK использует MATCH SIMPLE и не проверяется, но отдельный FK booking_id действует всегда. Успешность платежа и наличие объекта S3 проверяет сервис. Документы не входят в get_pet_files() и медицинскую историю.

### 18. `appointments` — Записи на процедуру или осмотр

| Поле | Тип | Назначение | NULL | По умолчанию | Ограничения |
| --- | --- | --- | --- | --- | --- |
| `appointment_id` | `SERIAL` | Идентификатор записи | Нет | Из последовательности | PK |
| `pet_id` | `INTEGER` | Записанный питомец | Нет | Нет | FK → pets.pet_id; EXCLUDE пересечений питомца |
| `staff_id` | `INTEGER` | Специалист: ветеринар или сотрудник | Нет | Нет | FK → users.user_id; EXCLUDE пересечений специалиста |
| `service_id` | `INTEGER` | Процедура/осмотр из каталога | Нет | Нет | FK → services.service_id |
| `starts_at` | `TIMESTAMPTZ` | Начало приёма | Нет | Нет | starts_at < ends_at; участвует в EXCLUDE |
| `ends_at` | `TIMESTAMPTZ` | Окончание приёма | Нет | Нет | ends_at > starts_at; участвует в EXCLUDE |

Все три FK используют ON DELETE RESTRICT и ON UPDATE NO ACTION.
Интервал — [starts_at, ends_at): приёмы могут идти подряд. Два EXCLUDE USING gist запрещают пересекающиеся записи одного специалиста или одного питомца, в том числе при конкурентной вставке. Используется уже подключённое расширение btree_gist.
Статуса, комментариев и времени создания нет. Отмена — DELETE строки, перенос — UPDATE времени. Право владельца на питомца и допустимую роль специалиста проверяет сервис. Таблица не требует бронирования проживания: возможен самостоятельный осмотр. Рабочие часы задаются конфигурацией сервиса; отдельного справочника рабочих смен пока нет.

## Индексы

PK и UQ создают уникальные индексы автоматически. Ниже перечислены дополнительные индексы; idx_payments_id_booking является уникальным целевым ключом для FK документов.

| Таблица | Индекс | Определение |
| --- | --- | --- |
| `appointments` | `idx_appointments_service` | `CREATE INDEX idx_appointments_service ON public.appointments USING btree (service_id)` |
| `pets` | `idx_pets_owner_id` | `CREATE INDEX idx_pets_owner_id ON public.pets USING btree (owner_id)` |
| `files` | `idx_files_card` | `CREATE INDEX idx_files_card ON public.files USING btree (card_id) WHERE (card_id IS NOT NULL)` |
| `files` | `idx_files_report` | `CREATE INDEX idx_files_report ON public.files USING btree (report_id) WHERE (report_id IS NOT NULL)` |
| `payments` | `idx_payments_booking` | `CREATE INDEX idx_payments_booking ON public.payments USING btree (booking_id, created_at DESC, payment_id DESC)` |
| `payments` | `idx_payments_created` | `CREATE INDEX idx_payments_created ON public.payments USING btree (created_at DESC, payment_id DESC)` |
| `payments` | `idx_payments_id_booking` | `CREATE UNIQUE INDEX idx_payments_id_booking ON public.payments USING btree (payment_id, booking_id)` |
| `daily_reports` | `idx_daily_reports_booking` | `CREATE INDEX idx_daily_reports_booking ON public.daily_reports USING btree (booking_id, report_date DESC)` |
| `booking_documents` | `idx_documents_booking` | `CREATE INDEX idx_documents_booking ON public.booking_documents USING btree (booking_id, issued_at DESC)` |
| `booking_documents` | `idx_documents_payment` | `CREATE INDEX idx_documents_payment ON public.booking_documents USING btree (payment_id, booking_id)` |
| `pet_activity_history` | `idx_activity_author` | `CREATE INDEX idx_activity_author ON public.pet_activity_history USING btree (recorded_by)` |
| `pet_activity_history` | `idx_activity_booking_time` | `CREATE INDEX idx_activity_booking_time ON public.pet_activity_history USING btree (booking_id, occurred_at DESC, activity_id DESC)` |
| `pet_activity_history` | `idx_activity_location` | `CREATE INDEX idx_activity_location ON public.pet_activity_history USING btree (location_id)` |

## Хранимые операции и триггеры

Эти операции уже реализованы в SQL. Уровень хранения должен вызывать их, а не заменять аналогичным расчётом в Java.

| Операция | Назначение |
| --- | --- |
| `get_payments(booking_id, status, created_from, created_to, limit, offset)` | Платежи с необязательными фильтрами; верхняя граница периода исключается; limit 1–1000, offset ≥ 0; порядок created_at DESC, payment_id DESC |
| `get_pet_files(pet_id)` | Метаданные файлов карты и отчётов всех проживаний питомца; не скачивает объекты S3 |
| `get_pending_medical_cards()` | Карты PENDING вместе с данными питомца и владельца |
| `get_pet_medical_history(pet_id)` | JSONB: питомец, карта, отчёты с именами авторов, файлы |
| `owner_is_banned(pet_id)` | Проверка бана владельца с блокировкой строк питомца и владельца |
| `validate_booking_owner_ban()` | Триггерная проверка разрешённых операций с бронью заблокированного владельца |
| `validate_service_owner_ban()` | Триггерная проверка добавления/увеличения заказанных услуг при бане |
| `confirm_booking_after_payment()` | Триггерное подтверждение брони после успешной оплаты |
| `CALL expire_bookings()` | Перевод просроченных AWAITING_PAYMENT в EXPIRED; вызывается сервисом/планировщиком |
| `calculate_booking_amount(start, end, room_price, services_total, discount)` | Общая PL/pgSQL-формула для предварительной оценки и процедуры пересчёта; проверяет даты, цены, процент 0–100 и предел NUMERIC(10,2) |
| `CALL recalculate_booking_total(id)` | База = проживание + все услуги; итог = round(база × (1 − discount_percent / 100), 2), при discount_percent = 100 итог 1 RUB; только AWAITING_PAYMENT без успешных оплат |
| `CALL check_out_booking(id)` | CHECKED_IN → COMPLETED; повторное завершение отклоняется |

Триггеры: `trg_validate_booking_owner_ban` — BEFORE INSERT/UPDATE bookings; `trg_validate_service_owner_ban` — BEFORE INSERT/UPDATE booking_services; `trg_confirm_booking_after_payment` — AFTER INSERT/UPDATE OF status payments.
Подтверждение оплаты выполняется в транзакции записи платежа: статус SUCCEEDED впервые, бронь AWAITING_PAYMENT, срок time_pay ещё не наступил после получения блокировки, сумма совпадает с total_amount, валюта RUB, владелец не заблокирован. Если условия не выполнены, SUCCEEDED сохраняется, бронь не подтверждается. Повторный успешный статус не подтверждает её заново.
Бан запрещает создание брони, замену питомца, увеличение периода, подтверждение и заселение, а также добавление/увеличение услуг. Уменьшение/удаление услуг, отмена, завершение проживания и медицинские отчёты разрешены. Снятие бана не переигрывает старые платежи.
Процедуры используют транзакцию вызывающего кода без внутреннего COMMIT. Для процедур с ID: 22023 — некорректный ID, P0002 — бронь не найдена, 23514 — неподходящий статус. get_pet_files() для неизвестного положительного ID возвращает пустой список; get_pet_medical_history() — P0002. Функции чтения не проверяют авторизацию пользователя API.

## Что изменено в последнем упрощении

- `booking_services`: составной PK заменён на `booking_service_id SERIAL PRIMARY KEY`. Пара `(booking_id, service_id)` сохраняет ограничение UNIQUE; FK, quantity и unit_price не изменены. В Entity один генерируемый ID, DTO данных содержит bookingServiceId.
- `pet_locations`: удалены code и is_active, имя стало уникальным.
- `feeding_records`: удалены activity_type, eaten_grams, notes; offered_grams заменён на grams; составной FK заменён простым по activity_id. У родительской истории удалён ненужный UQ (activity_id, activity_type).
- `promo_codes`: discount_value заменён на discount_percent; удалены discount_type, valid_from, valid_until. Остались код, процент и is_active плюс PK.
- Полностью удалены promo_redemptions, loyalty_transactions и их индексы. Замещающие таблицы не добавлялись.
- Помимо этого упрощения позднее добавлены users.telegram_id и bookings.discount_percent (см. таблицы выше). У payments сохраняется ранее добавленный уникальный индекс (payment_id, booking_id).
- init.sql выполняет полное пересоздание без переноса данных. seed.sql — отдельный запуск заполнения, включая справочник мест.

## Решения для диаграммы классов

- Используется модульный монолит Spring Boot с тремя уровнями в функциональных модулях: Controller → Service → Repository. Все модули имеют доступ к общей sanatorium.public; запрета чтения чужих таблиц нет. Авторизация запросов выполняется независимо от прав подключения к БД.
- Платежи обслуживает внутренний модуль Payment. Его банковская интеграция заменяется MockBankClient/MockBankApi, а не самим сервисом платежей. Mock принимает номер карты, срок действия, CVV и сумму. Номер проверяется по алгоритму Луна; корректный тестовый запрос даёт HTTP 200, некорректный — ошибку. Формат срока/CVV и положительность суммы проверяются отдельно: Лун их не проверяет и не подтверждает существование карты или наличие денег.
- Реквизиты карты передаются только в оперативную обработку mock; в БД, журнал платежей, документы и логи номер карты/CVV не записываются. Реальная сумма определяется сохранённой стоимостью брони, а не произвольной суммой клиента. Реализация банковского mock и HTTP-операций оплаты остаётся следующим этапом. Контроллеры входа и хранения документов уже реализованы.
- AuthService и TelegramLoginVerifier проверяют подпись Telegram Login Widget и используют users.telegram_id. Новый профиль создаётся с ролью OWNER и обязательными email/phone; единая цепочка Spring Security проверяет доступ ко всем HTTP-операциям. Контракт — [auth.md](auth.md). FileService загружает и скачивает DOCX медицинской карты; редактора DOCX внутри приложения нет.
- Результат оплаты и сумма чека при 100% скидке — 1 RUB, а не нулевая оплата с чеком на другую сумму.

Выбран вариант 1 согласования Spring StateMachine с SQL: сохраняются существующий триггер подтверждения оплаты и процедуры. StateMachine проверяет допустимость команд и координирует вызовы. После SQL-операции сервис перечитывает сохранённый статус и синхронизирует машину с ним. Источник фактического состояния — БД; независимое повторное подтверждение брони из Java не выполняется.

Продление в модуле Booking оформляется отдельной бронью и оплачивается отдельно.
Банковские возвраты и реальные каналы уведомлений ещё не реализованы.

## Диаграмма классов этапа 3

[Исходник PlantUML](UML/classDiagram.plantuml) содержит шесть самостоятельных представлений Java-классов. Предметная модель соответствует 18 таблицам и всем 110 полям текущей БД и реализована в `backend/common-model`. Представление модуля Booking обновлено по реализованным контроллерам, сервисам и репозиториям; описание — [booking.md](booking.md). Другие представления содержат также проектируемые классы. Реализованные операции хранения файлов Medical и Payment описаны в [storage.md](storage.md).

| Представление | PNG | SVG для масштабирования |
| --- | --- | --- |
| Общая архитектура | [Просмотр](img/classDiagram.png) | [Открыть SVG](img/classDiagram.svg) |
| Предметная модель | [Просмотр](img/classDomain.png) | [Открыть SVG](img/classDomain.svg) |
| Модуль Auth | [Просмотр](img/classAuth.png) | [Открыть SVG](img/classAuth.svg) |
| Модуль Booking | [Просмотр](img/classBooking.png) | [Открыть SVG](img/classBooking.svg) |
| Модуль Medical | [Просмотр](img/classMedical.png) | [Открыть SVG](img/classMedical.svg) |
| Модуль Payment | [Просмотр](img/classPayment.png) | [Открыть SVG](img/classPayment.svg) |

## Java-модели

Модуль `web:common-model:1.0-SNAPSHOT` собирается из корня проекта командой `.\gradlew.bat build` на JDK 17 (Linux/macOS: `./gradlew build`). Gradle Wrapper использует версию 9.6.0, как в `IS-lab2`. Зависимости Jakarta Persistence API и Jakarta Validation API согласованы через BOM Spring Boot 4.2.0 вместе с зависимостями приложений. Все Entity и enum находятся в коротком пакете `model`, DTO — в `dto`, преобразование моделей — в `mapper`. Для следующих уровней принят тот же нейминг пакетов: `repository`, `service`, `web`. Готовый JAR находится в `backend/common-model/build/libs`. Общий модуль подключён к функциональным библиотекам и единственному приложению app; провайдеры JPA и валидации подключаются через Spring Boot starters. Сам `common-model` приложение не запускает.

| Таблица | Entity |
| --- | --- |
| `users` | [User](../backend/common-model/src/main/java/model/User.java) |
| `pets` | [Pet](../backend/common-model/src/main/java/model/Pet.java) |
| `room_categories` | [RoomCategory](../backend/common-model/src/main/java/model/RoomCategory.java) |
| `rooms` | [Room](../backend/common-model/src/main/java/model/Room.java) |
| `bookings` | [Booking](../backend/common-model/src/main/java/model/Booking.java) |
| `services` | [AdditionalService](../backend/common-model/src/main/java/model/AdditionalService.java) |
| `booking_services` | [BookingServiceItem](../backend/common-model/src/main/java/model/BookingServiceItem.java) |
| `pet_medical_cards` | [MedicalCard](../backend/common-model/src/main/java/model/MedicalCard.java) |
| `daily_reports` | [DailyReport](../backend/common-model/src/main/java/model/DailyReport.java) |
| `files` | [StoredFile](../backend/common-model/src/main/java/model/StoredFile.java) |
| `payments` | [Payment](../backend/common-model/src/main/java/model/Payment.java) |
| `vet_profiles` | [VetProfile](../backend/common-model/src/main/java/model/VetProfile.java) |
| `appointments` | [Appointment](../backend/common-model/src/main/java/model/Appointment.java) |
| `pet_locations` | [PetLocation](../backend/common-model/src/main/java/model/PetLocation.java) |
| `pet_activity_history` | [PetActivity](../backend/common-model/src/main/java/model/PetActivity.java) |
| `feeding_records` | [FeedingRecord](../backend/common-model/src/main/java/model/FeedingRecord.java) |
| `promo_codes` | [PromoCode](../backend/common-model/src/main/java/model/PromoCode.java) |
| `booking_documents` | [BookingDocument](../backend/common-model/src/main/java/model/BookingDocument.java) |

Enum-типы `UserRole`, `BookingStatus`, `PaymentStatus`, `VerificationStatus`, `ActivityType`, `DocumentType` размечены `@Enumerated(EnumType.STRING)`: в БД сохраняются их строковые имена, совпадающие с SQL CHECK.

Все 18 классов размечены `@Entity` и `@Table(schema = "public")`. Скалярные поля имеют `@Column` с SQL-именем, nullable, длиной, precision/scale и уникальностью там, где это требуется. TEXT отображается через `columnDefinition = "text"`, а не `@Lob`. Первичные ключи отмечены `@Id`; SERIAL использует `@GeneratedValue(strategy = IDENTITY)`. У `BookingServiceItem` один `@Id` — bookingServiceId; уникальность пары bookingId/serviceId задана через `@UniqueConstraint`. Отдельного класса составного ключа нет. Новый ID передаётся в `BookingServiceItemData`, но не принимается в `BookingServiceItemRequest`, поскольку генерируется сервером. Ключи `VetProfile.userId` и `FeedingRecord.activityId` назначаются из существующей родительской записи и не генерируются повторно.

Сохранены public-конструктор без аргументов, конструктор со всеми скалярными полями и getter/setter. FK записываются через поля ID; для навигации добавлены 22 связи `@ManyToOne`/`@OneToOne` с `fetch = LAZY` и `@JoinColumn(insertable = false, updatable = false)`, без каскадного удаления. Эти связи заполняются при загрузке Entity из БД, изменяются через соответствующий ID и перечитываются через refresh или новую загрузку. Связь документа с платежом использует уникальный payment_id; соответствие payment_id и booking_id продолжает проверять составной FK в SQL. Генерация схемы по Entity не заменяет db/init.sql: в приложении используется `spring.jpa.hibernate.ddl-auto=validate`.

SQL INTEGER/SERIAL отображаются в `Integer` (либо `int` для обязательных счётчиков), BIGINT — в `Long`, NUMERIC — в `BigDecimal`, DATE — в `LocalDate`, TIMESTAMPTZ — в `OffsetDateTime`. Nullable-числа используют ссылочные типы, поэтому NULL не подменяется нулём. Для boolean-полей `isBanned`, `isAvailable`, `isActive` используются пары `getIsX`/`setIsX`: это сохраняет JavaBean-имена свойств, соответствующие колонкам `is_x`.

У `Payment.currency` указан `columnDefinition = "bpchar(3)"`: bpchar — имя PostgreSQL для CHAR(3), которое JDBC возвращает при проверке схемы Hibernate. SQL-тип колонки остаётся CHAR(3).

Конструктор без аргументов задаёт постоянные значения по умолчанию: статусы, валюту RUB, bucket, quantity = 1 и флаги активности. SERIAL-ID, `createdAt`, `issuedAt`, `reportDate` и `timePay` формируются PostgreSQL. Для дат и времени с SQL DEFAULT установлено `insertable = false, updatable = false`: JPA не отправляет NULL вместо DEFAULT и не заменяет время БД временем JVM. После persist/flush необходимо вызвать refresh, если нужны эти значения в текущем объекте. Присваивание таким полям не записывает их в БД. Идентификаторы SERIAL возвращаются через механизм IDENTITY.

Расчёты стоимости, переходы статусов и проверки доступа в Entity не выполняются. Они остаются в хранимых операциях, репозиториях и сервисах согласно выбранной архитектуре. Банковские реквизиты и содержимое файлов в эти модели не входят: `StoredFile` и `BookingDocument` содержат только метаданные объектов SeaweedFS.

Хранение файлов реализовано в `common-storage`, `medical` и `payment`:
FileService записывает DOCX медкарты в S3 и метаданные в `files`, DocumentService
хранит готовые PDF и строки `booking_documents`. Список медицинских файлов
получается через PL/pgSQL-функцию get_pet_files. Новые таблицы или колонки
для подключения S3 не добавлялись. Подробности — [файловое хранилище](storage.md).

### DTO

Для каждой из 18 Entity в пакете `dto` созданы два класса в стиле IS-lab2: `XData` и `XRequest` с публичными полями. `XData` содержит скалярные данные записи и ID связанных объектов; в нём нет JPA-аннотаций и вложенного графа Entity. `mapper.EntityMapper.toData` преобразует каждую Entity в соответствующий `XData`, не обращаясь к навигационным связям. Это DTO данных для приложения; будущие контроллеры определяют, какие поля доступны конкретной роли.

`XRequest` содержит вводимые поля, без SERIAL-ID и времени создания. Значения по умолчанию активности и quantity совпадают с моделями. Обязательность, длины, диапазоны и точность чисел заданы через Jakarta Validation; для дат брони и приёма проверяется порядок, для файла — ровно один владелец, для чека — наличие paymentId, для промокода — верхний регистр без пробелов по краям. Уникальность, существование FK и разрешение действий проверяют БД и сервис.

В `UserRequest` нет role, isBanned и telegramId: их определяет сервер. `BookingRequest` не принимает стоимость, процент скидки и статус; `BookingServiceItemRequest` не принимает unitPrice. В `PaymentRequest` только bookingId и idemKey: сумма, валюта и состояние определяются сервером. `MedicalCardRequest` не принимает результат проверки. Файловые запросы содержат принадлежность и метаданные ввода; bucket, s3ObjectKey и sizeBytes определяет загрузка в хранилище. Содержимое файла передаётся отдельно от DTO. Автоматического преобразования Request в готовую к persist Entity нет: сервис должен заполнить вычисляемые и служебные поля и выполнить необходимые хранимые операции.
