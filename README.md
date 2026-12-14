# Курсовой проект: санаторий для питомцев

Backend — модульный монолит на Java 17 и Spring Boot 4.2.0.
Запускается одно приложение `web.SanatoriumApplication`, один HTTP-сервер
на порту 8080 и один пул соединений к PostgreSQL `sanatorium.public`.
В БД 18 таблиц; файлы хранятся в SeaweedFS через S3 API.
Frontend на React находится в `frontend`; его сборка включается в тот же JAR.
На `/` доступны вход и регистрация через Telegram, на `/success` — результат входа.

## Структура Gradle

Один Gradle-проект с восемью подпроектами и общим Wrapper 9.6.0:

| Модуль | Назначение |
| --- | --- |
| [app](backend/app) | Единственное Spring Boot приложение, общая конфигурация, исполняемый JAR |
| [auth](backend/auth) | Telegram-вход, регистрация, JWT и собственный профиль |
| [booking](backend/booking) | Питомцы, каталоги, промокоды и бронирования |
| [medical](backend/medical) | Медкарты, проверка ветеринаром, медицинская история и версии DOCX |
| [payment](backend/payment) | Оплата через MockBankApi, состояния платежей и хранение готовых PDF |
| [common-model](backend/common-model) | 18 JPA Entity, 6 enum-типов, 36 базовых DTO и EntityMapper |
| [common-security](backend/common-security) | Единая JWT-проверка, правила HTTP-доступа и обработка ошибок |
| [common-storage](backend/common-storage) | Общий S3-клиент и работа с объектами SeaweedFS |

Только `app` применяет плагин Spring Boot. Остальные модули — библиотеки,
включаемые в приложение; их не нужно запускать отдельно. Внутри функциональных
модулей используются три уровня Controller → Service → Repository.
Сохранён нейминг пакетов из `IS-lab2`: `model`, `dto`, `mapper`, `web`,
`service`, `repository`, `config`.

Архитектура и уточнения SRS: [docs/architecture.md](docs/architecture.md).
Полная структура БД: [docs/database.md](docs/database.md).

## Запуск

Требуются JDK 17, Docker Engine и Node.js (установленная версия 24 подходит).
Gradle устанавливает frontend-зависимости через `npm ci` и собирает React через Vite.
Из корня проекта:

```powershell
docker compose up -d --wait
.\gradlew.bat bootRun
```

Приложение доступно на `http://localhost:8080`. `bootRun` делегирует запуск
задаче `:app:bootRun`; её можно вызывать напрямую.
В Linux/macOS используется `./gradlew bootRun`.

В корневом `.env` задайте `JWT_SECRET` — Base64 случайных минимум 32 байт.
Для входа нужны `TELEGRAM_BOT_TOKEN` и `TELEGRAM_BOT_USERNAME` одного бота.
Шаблон — [.env.example](.env.example),
инструкции — [docs/auth.md](docs/auth.md). Секреты в Git не добавляются.
Переменные окружения имеют приоритет над `.env`.

```powershell
.\gradlew.bat build
java -jar backend/app/build/libs/sanatorium-1.0-SNAPSHOT.jar
```

Единственный исполняемый JAR находится в `backend/app/build/libs`;
JAR остальных модулей — внутренние библиотеки. `bootRun` использует корень
проекта как рабочую папку. При запуске JAR также используйте корень проекта,
чтобы прочитать `.env`.

| Переменная | По умолчанию | Назначение |
| --- | --- | --- |
| `APP_PORT` | `8080` | Единый HTTP-порт |
| `POSTGRES_HOST` | `127.0.0.1` | Адрес PostgreSQL |
| `POSTGRES_PORT` | `55432` | Порт PostgreSQL на хосте |
| `POSTGRES_USER` | `sanatorium_admin` | Пользователь БД |
| `POSTGRES_PASSWORD` | `sanatorium_dev_password` | Пароль БД |
| `BOOKING_TIME_ZONE` | `Europe/Moscow` | Часовой пояс дат проживания |
| `BOOKING_EXPIRATION_DELAY` | `30s` | Период проверки срока оплаты |
| `S3_PORT` | `8333` | Порт SeaweedFS на хосте |
| `S3_ENDPOINT` | `http://127.0.0.1:8333` | Адрес S3 API для приложения |
| `S3_REGION` | `us-east-1` | Регион подписи S3-запросов |
| `S3_BUCKET` | `sanatorium-private` | Bucket документов |
| `S3_ACCESS_KEY`, `S3_SECRET_KEY` | Из `.env.example` | Ключи SeaweedFS |

Единая конфигурация находится в
[application.yml](backend/app/src/main/resources/application.yml).
Hibernate работает с `ddl-auto=validate`, `spring.sql.init.mode=never`:
структуру создают SQL-скрипты. JPA не пересоздаёт таблицы при запуске.
Пул HikariCP содержит максимум 5 соединений; имя подключения — `sanatorium`.
Стандартные переменные `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`,
`SPRING_DATASOURCE_PASSWORD` позволяют переопределить подключение.

## Реализованные операции

- Auth: проверка Telegram Login Widget, регистрация OWNER, выдача JWT, `/api/auth/me`.
- Booking: питомцы, каталоги, доступность, предварительная стоимость, создание и
  изменение броней, промокоды, отмена, продление, заселение и завершение проживания.
  Переходы проверяет Spring StateMachine; пересчёт, истечение срока и завершение
  вызывают процедуры PL/pgSQL. Планировщик освобождает просроченные брони.
- Medical: создание и изменение медкарт, очередь и проверка ветеринаром,
  медицинская история; загрузка версий DOCX, список и скачивание файлов.
  Изменение аллергий или новая версия документа возвращают карту в PENDING.
- Payment: оплата брони через банковский mock с проверкой Луна, защита от повторной
  оплаты, Spring StateMachine, отмена активных попыток при закрытии брони;
  загрузка, список и скачивание готовых PDF договоров, актов и чеков.
- Общая авторизация, проверка ролей/принадлежности данных и транзакционные записи.

Отчёты, активность и расписание приёмов пока не реализованы через API.
Подробности: [auth.md](docs/auth.md), [booking.md](docs/booking.md),
[medical.md](docs/medical.md), [payment.md](docs/payment.md), [storage.md](docs/storage.md).
Единый контракт для Postman: [sanatorium.openapi.json](docs/api/sanatorium.openapi.json).
Отдельные представления контракта: [вход и документы](docs/api/auth-files.openapi.json),
[бронирование](docs/api/booking.openapi.json), [медкарты](docs/api/medical.openapi.json),
[оплата](docs/api/payment.openapi.json).
Все используют один адрес 8080.
Запуск страницы, привязка Telegram и HTTPS-туннель: [docs/frontend.md](docs/frontend.md).

## PostgreSQL и файловое хранилище

Docker Compose запускает PostgreSQL 17 и SeaweedFS 4.56.
При первом запуске автоматически выполняется `db/init.sql`: создаётся пустая
структура `sanatorium.public`. Данные загружаются отдельно:

```powershell
docker compose exec -T postgres psql -X -v ON_ERROR_STOP=1 -U sanatorium_admin -d sanatorium -f /workspace/db/seed.sql
```

SeaweedFS создаёт bucket `sanatorium-private`. Данные PostgreSQL сохраняются
в volume `pgdata`, объекты и служебные метаданные SeaweedFS — в `seaweeddata`.
Остановка с сохранением данных: `docker compose down`.
Compose запускает инфраструктуру, а приложение — Gradle или `java -jar`.

Содержимое файлов находится в S3, метаданные — в `files` и `booking_documents`.
При откате транзакции загруженный объект удаляется. При запуске приложение
проверяет доступ к bucket, поэтому PostgreSQL и SeaweedFS должны быть доступны.

```powershell
docker compose ps
docker compose exec postgres psql -U sanatorium_admin -d sanatorium
```

Для создания чистой БД используйте следующую команду.
`db/init.sql` удаляет существующую `sanatorium` вместе с данными, затем создаёт
пустую структуру. Для перехода на монолит пересоздавать БД не требуется.

```powershell
docker compose exec -T postgres psql -X -v ON_ERROR_STOP=1 -U sanatorium_admin -d postgres -f /workspace/db/init.sql
```

При изменённом `POSTGRES_USER` замените пользователя в командах.
Скрипты используют команды `psql` и запускаются именно через `psql`.
Изменение пароля в `.env` не меняет пароль уже существующего пользователя БД.

Существующие SQL-проверки после загрузки демонстрационных данных:

```powershell
docker compose exec -T postgres sh /workspace/tests/run.sh
```

## Диаграммы

Исходники находятся в [docs/UML](docs/UML).
Компоненты: [PlantUML](docs/UML/components.plantuml), [PNG](docs/img/componentsUML.png).
Развёртывание: [PlantUML](docs/UML/deployment.plantuml), [PNG](docs/img/deploymentUML.png).
Классы: [PlantUML](docs/UML/classDiagram.plantuml), [общая архитектура](docs/img/classDiagram.svg).
Модели БД: [логическая](docs/img/ER-model.svg), [даталогическая](docs/img/датологическая.svg).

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
