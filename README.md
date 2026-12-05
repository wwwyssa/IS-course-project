# Курсовой проект: санаторий для питомцев

Проект использует PostgreSQL 17: одну базу `sanatorium`, схему `public` и 18 таблиц.

Полное описание всех таблиц, полей, ограничений, связей, индексов и хранимых
операций находится в [docs/database.md](docs/database.md).
Схемы для draw.io расположены в [docs/UML](docs/UML).
Предпросмотр: [логическая модель](docs/img/ER-model.svg),
[даталогическая модель с типами полей](docs/img/датологическая.svg).
Проект диаграммы классов: [PlantUML](docs/UML/classDiagram.plantuml),
[общая архитектура](docs/img/classDiagram.svg).

## Java-модели

В `backend/common-model` реализованы 18 JPA Entity, 6 enum-типов и 36 DTO.
Общий модуль подключён ко всем четырём микросервисам. Требуется JDK 17;
Gradle 9.6.0 запускается через Wrapper, как в `IS-lab2`.

```powershell
.\gradlew.bat build
```

[Исходники Entity и enum](backend/common-model/src/main/java/model)
содержат `@Entity`, `@Table`, `@Id`, маппинг колонок и связей через Jakarta Persistence.
У `booking_services` обычный ключ `booking_service_id`; пара `(booking_id, service_id)` уникальна.
Денежные значения представлены `BigDecimal`, даты — `LocalDate`, моменты времени —
`OffsetDateTime`. Соответствие таблицам и правила заполнения описаны в
[документации моделей](docs/database.md#java-модели).

Пакеты называются как в `IS-lab2`: модели и enum находятся в `model`,
DTO — в [dto](backend/common-model/src/main/java/dto).
Для каждой Entity есть `XData` и `XRequest`; запросы имеют Jakarta Validation-аннотации.
[EntityMapper](backend/common-model/src/main/java/mapper/EntityMapper.java)
преобразует Entity в плоские DTO со ссылками через ID.
Для следующих уровней используется тот же стиль: `repository`, `service`,
`web`, `dto`, `mapper`. JAR собирается в `backend/common-model/build/libs`.
В Linux/macOS команда сборки — `./gradlew build`.

## Запуск микросервисов

Созданы четыре самостоятельных приложения Spring Boot 4.2.0 на Java 17.
Каждое подключает `common-model`, видит все 18 Entity и использует общую БД
`sanatorium`, схему `public`. Версии зависимостей согласованы через Spring Boot BOM.

Сначала запустите PostgreSQL командой из следующего раздела. Затем выполните
нужную команду из корня проекта в отдельном терминале для каждого сервиса:

| Сервис | Порт | Команда |
| --- | --- | --- |
| [Auth & User](backend/auth-user-service) | 8081 | `.\gradlew.bat :auth-user-service:bootRun` |
| [Booking](backend/booking-service) | 8082 | `.\gradlew.bat :booking-service:bootRun` |
| [Medical](backend/medical-service) | 8083 | `.\gradlew.bat :medical-service:bootRun` |
| [Payment](backend/payment-service) | 8084 | `.\gradlew.bat :payment-service:bootRun` |

Сборка всех приложений — `.\gradlew.bat build`; готовые исполняемые JAR находятся
в `backend/<имя-сервиса>/build/libs`. Их также можно запускать из корня проекта:

```powershell
java -jar backend/auth-user-service/build/libs/auth-user-service-1.0-SNAPSHOT.jar
```

Точки входа находятся в пакете `web`. Сканируются пакеты `web`, `service`,
`repository`, `mapper`, `config`; JPA-сущности берутся из `model`, будущие
Spring Data репозитории — из `repository`. Контроллеры и бизнес-операции будут
добавляться при реализации соответствующих уровней.

Параметры подключения заданы в `application.yml` каждого сервиса. При запуске
из корня проекта читается необязательный `.env` в формате `KEY=value`;
переменные окружения имеют приоритет. `bootRun` использует корень проекта как
рабочую папку. Для собственных настроек можно скопировать `.env.example` в `.env`.

| Переменная | По умолчанию | Назначение |
| --- | --- | --- |
| `POSTGRES_HOST` | `127.0.0.1` | Адрес PostgreSQL |
| `POSTGRES_PORT` | `55432` | Порт PostgreSQL на хосте |
| `POSTGRES_USER` | `sanatorium_admin` | Пользователь БД |
| `POSTGRES_PASSWORD` | `sanatorium_dev_password` | Пароль БД |
| `AUTH_USER_PORT` | `8081` | Порт Auth & User |
| `BOOKING_PORT` | `8082` | Порт Booking |
| `MEDICAL_PORT` | `8083` | Порт Medical |
| `PAYMENT_PORT` | `8084` | Порт Payment |

Стандартные параметры Spring `SPRING_DATASOURCE_URL`,
`SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` позволяют полностью
переопределить подключение, например при запуске backend в контейнере.

У всех приложений `spring.jpa.hibernate.ddl-auto=validate` и
`spring.sql.init.mode=never`: при запуске проверяется существующая структура БД.
Схему создаёт `db/init.sql`, данные загружаются отдельно через `db/seed.sql`.
При отсутствии БД или несовпадении Entity со схемой приложение завершится
с ошибкой. У каждого сервиса собственный пул HikariCP с максимумом 5 соединений;
имя сервиса передаётся в PostgreSQL как `application_name`.

## Запуск PostgreSQL и SeaweedFS

```powershell
docker compose up -d --wait
```

При первом запуске автоматически выполняется `db/init.sql`: создаётся пустая
структура БД. Данные загружаются отдельно через `db/seed.sql` и сохраняются в Docker volume.
SeaweedFS 4.56 запускает S3 API и создаёт bucket `sanatorium-private`.
Файлы, buckets и внутренние метаданные SeaweedFS сохраняются в volume `seaweeddata`.

| Параметр | Значение по умолчанию |
| --- | --- |
| Сервер | `127.0.0.1` |
| Порт | `55432` |
| Пользователь | `sanatorium_admin` |
| Пароль | `sanatorium_dev_password` |
| База | `sanatorium` |

Для изменения настроек скопируйте `.env.example` в `.env` перед первым запуском.
Изменение пароля в `.env` не меняет пароль уже существующего пользователя БД.

```powershell
docker compose ps
docker compose exec postgres psql -U sanatorium_admin -d sanatorium
```

Остановка с сохранением данных: `docker compose down`.
Compose запускает PostgreSQL и SeaweedFS. Приложения backend запускаются через
`bootRun` или `java -jar`, как описано выше.

## Файловое хранилище

Общий модуль [common-storage](backend/common-storage) подключён к Medical и Payment.
Он использует AWS SDK for Java 2.60.0 для загрузки, потокового скачивания и удаления
объектов через S3 API. При запуске оба сервиса проверяют доступ к bucket.

| Переменная | По умолчанию | Назначение |
| --- | --- | --- |
| `S3_PORT` | `8333` | Порт SeaweedFS на хосте |
| `S3_ENDPOINT` | `http://127.0.0.1:8333` | Адрес S3 API для backend |
| `S3_REGION` | `us-east-1` | Регион подписи S3-запросов |
| `S3_BUCKET` | `sanatorium-private` | Bucket для документов |
| `S3_ACCESS_KEY`, `S3_SECRET_KEY` | Из `.env.example` | Ключи SeaweedFS и backend |

S3 API доступен только на loopback-интерфейсе хоста и требует подпись запроса.
Medical и Payment читают те же переменные из окружения или корневого `.env`.
При изменении порта в `.env` согласуйте `S3_PORT` и `S3_ENDPOINT`.

В Medical реализованы `FileRepository` и `FileService`: загрузка DOCX медкарты,
скачивание файлов и получение списка через PL/pgSQL-функцию `get_pet_files`.
В Payment реализованы `DocumentRepository` и `DocumentService` для хранения
готовых PDF договоров, актов и чеков. Содержимое находится в SeaweedFS;
метаданные — в существующих `files` и `booking_documents`.

Это сервисный слой: HTTP-контроллеры документов будут подключены вместе
с Telegram-авторизацией. Методы принимают ID уже установленного сервером
пользователя и проверяют его роль и принадлежность документов.

Форматы, ограничения, правила доступа и работа с транзакциями описаны
в [docs/storage.md](docs/storage.md).

## Создание чистой БД

`db/init.sql` удаляет существующую базу `sanatorium` со всеми данными,
затем создаёт её заново. Все таблицы после этого пустые.

```powershell
docker compose exec -T postgres psql -X -v ON_ERROR_STOP=1 -U sanatorium_admin -d postgres -f /workspace/db/init.sql
```

Изменение SQL-файлов не обновляет существующий Docker volume автоматически.
Для применения текущей структуры используйте пересоздание командой выше.
Миграции для этих изменений не нужны.

## Проверки

Перед проверками выполните заполнение через `db/seed.sql`, как описано ниже.

```powershell
docker compose exec -T postgres sh /workspace/tests/run.sh
```

Проверяются ограничения, расчёты, платёжные операции, процедуры, медицинская
история, новые таблицы и конкурентные бронирования. Основные проверки откатываются;
конкурентные тесты удаляют свои записи. Значения последовательностей могут увеличиваться.

## Заполнение демонстрационными данными

```powershell
docker compose exec -T postgres psql -X -v ON_ERROR_STOP=1 -U sanatorium_admin -d sanatorium -f /workspace/db/seed.sql
```

Скрипты используют команды `psql`; их нужно запускать через `psql`, а не как
произвольный SQL в редакторе JDBC. Если имя пользователя изменено в `.env`,
замените его в командах выше.

## Задание этапа 1
- Согласовать с преподавателем предметную область, для которой будет разрабатываться информационная система.
- Составить подробное текстовое описание предметной области.
- Сформулировать, зачем нужна информационная система для представленной предметной области, какие задачи она позволит решить.
- Составить функциональные/нефункциональные требования к разрабатываемой информационной системе.
- Построить модели основных прецедентов (прецеденты согласуются с преподавателем), составить их описание.
- Предложить архитектуру будущей системы. При составлении архитектуры необходимо учитывать, что все этапы курсовой работы необходимо будет демонстрировать на сервере helios. 
- Согласовать с преподавателем технологии и фреймворки, которые будут использоваться при реализации системы. 
- Для реализации системы можно использовать:
 1. Frontend: React, Angular, Vue, Next JS, JSF, Spring MVC (Thymeleaf или другой шаблонизатор).
 2. Backend: основанный на Jakarta EE или Spring MVC
 3. БД: PostgreSQL
- Составить отчет (https://docs.google.com/document/d/1pcsqWzhaHZhKG6agFsOuIaJ5jmtMz5iY/edit?usp=sharing&ouid=106024926439249091982&rtpof=true&sd=true).
