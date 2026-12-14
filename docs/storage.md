# Файловое хранилище

## Запуск

Из корня проекта:

```powershell
docker compose up -d --wait
docker compose ps
.\gradlew.bat build
```

Монолит запускается одной командой:

```powershell
.\gradlew.bat bootRun
```

Модули Medical и Payment работают внутри одного процесса Spring Boot на порту 8080.
SeaweedFS 4.56 работает
в режиме `mini`: master, volume, filer и S3 gateway находятся в одном процессе.
Bucket из `S3_BUCKET` создаётся при запуске, если отсутствует. Весь `/data`, включая
внутреннюю БД filer `/data/filerldb2`, хранится в Docker volume `seaweeddata`.
Обычный `docker compose down` сохраняет данные; `down -v` удаляет volumes.

Снаружи контейнера опубликован только S3 API: `127.0.0.1:8333`. Адрес для backend
задаётся `S3_ENDPOINT`; backend в другом контейнере должен использовать
`http://seaweedfs:8333`. Master/filer/volume не публикуются на хост.
Admin UI и WebDAV отключены. SeaweedFS требует подпись S3-запросов; прямой
анонимный GET не используется для скачивания документов.

Ключи задаются `S3_ACCESS_KEY` и `S3_SECRET_KEY`. Compose передаёт их SeaweedFS
как `AWS_ACCESS_KEY_ID` и `AWS_SECRET_ACCESS_KEY`, а приложение использует их
через `storage.s3`. Параметры, значения для локальной разработки и настройки
PostgreSQL перечислены в [шаблоне окружения](../.env.example). При смене
параметров нужно перезапустить соответствующие контейнеры и приложение.

## Общий модуль

[common-storage](../backend/common-storage) — обычная Java-библиотека,
подключённая к модулям Medical, Payment и запускающему модулю app.
Версия AWS SDK for Java — 2.60.0; используется синхронный S3Client с path-style
адресацией и URLConnection HTTP-клиентом.

| Класс | Назначение |
| --- | --- |
| `storage.ObjectStorage` | Интерфейс put/get/delete и проверки bucket |
| `storage.S3ObjectStorage` | Реальные вызовы S3 API через AWS SDK |
| `storage.StoredObject` | Bucket, key, размер и MIME-тип загруженного объекта |
| `storage.DownloadedObject` | Поток содержимого, размер и MIME-тип; вызывающий код закрывает его |
| `storage.ObjectNotFoundException` | Объект отсутствует в S3 |
| `storage.ObjectStorageException` | Ошибка S3/сети/прав доступа к хранилищу |
| `storage.TransactionalObjectWriter` | Загрузка с компенсационным удалением при rollback БД |
| `config.S3Properties` | Проверяемые параметры подключения без вывода ключей в toString |
| `config.S3StorageConfiguration` | Единственные S3 beans приложения, общие для Medical и Payment |

Таймаут подключения — 5 секунд, сокета и одной попытки — 30 секунд,
общего S3-вызова — 60 секунд. При запуске приложения выполняется HeadBucket:
неверные ключи, отсутствующий bucket или недоступное хранилище приводят
к ошибке запуска, а не к работе с подменным локальным каталогом.

## Медицинские карты

[FileService](../backend/medical/src/main/java/service/FileService.java)
предоставляет методы:

- `uploadMedicalCard(actorId, cardId, filename, content)` — записывает новую
  DOCX-версию медкарты и возвращает StoredFileData;
- `download(actorId, fileId)` — возвращает метаданные и поток файла;
- `getPetFiles(actorId, petId)` — возвращает медицинские файлы питомца
  через существующую функцию PostgreSQL `public.get_pet_files(petId)`.

Загружать DOCX могут STAFF, VET и ADMIN. Скачивать и получать список могут
эти сотрудники и OWNER соответствующего питомца. Пользователь и его роль
читаются из БД. Методы не принимают роль или ownerId со слов клиента.
Блокировка владельца не отменяет чтение собственной медицинской информации.

При загрузке проверяются существование карты, расширение DOCX, размер
от 1 байта до 10 MiB и структура OOXML: `[Content_Types].xml` с типом главного
Word-документа и `word/document.xml`. Архив ограничен 1024 элементами
и 32 MiB распакованных данных; внешние XML-сущности/DTD запрещены.
Строка карты блокируется до окончания транзакции. Успешная загрузка новой
версии сбрасывает её `ver_status` в PENDING в той же транзакции, что и запись
метаданных файла. Ошибка загрузки или сохранения не меняет прежний статус.
Файл переименовывается в уникальный S3 key:

```text
medical-cards/<cardId>/<UUID>.docx
```

Каждая загрузка создаёт отдельную строку `files` с card_id, bucket,
s3_object_key, original_name, type и size_bytes. report_id остаётся NULL.
file_id и created_at получаются из PostgreSQL. Перезаписи прежнего объекта
под тем же key нет; прежние версии доступны в общем списке файлов.
Создание карты, изменение аллергий и проверка описаны в [medical.md](medical.md).

Скачивание также поддерживает файлы ежедневных отчётов, уже описанные
в `files`: принадлежность проверяется через отчёт, бронь и питомца.
Публичной прямой ссылки на S3 для этого не требуется.

## Договоры, акты и чеки

[DocumentService](../backend/payment/src/main/java/service/DocumentService.java)
сохраняет готовые PDF и их метаданные, возвращает список документов брони
и скачивает документ по ID. Загружать могут STAFF и ADMIN; читать — они же
и OWNER питомца, которому принадлежит бронь. VET не получает финансовые
документы только на основании ветеринарной роли.

Проверяются тип CONTRACT/ACT/RECEIPT, номер длиной до 100 символов,
расширение PDF, сигнатура `%PDF-` и размер до 10 MiB. Это проверка формата
входа для хранения, а не генератор или полноценный анализатор PDF.
Для RECEIPT требуется платёж SUCCEEDED той же брони. Если paymentId передан
для другого типа документа, он также должен относиться к этой брони.
Составной FK в БД остаётся дополнительной гарантией соответствия платежа.

```text
booking-documents/<bookingId>/<UUID>.pdf
```

Метаданные записываются в существующую таблицу `booking_documents`;
document_id, issued_at и created_at выдаёт БД. Генерация PDF договоров,
актов и чеков будет использовать этот сервис хранения при реализации
соответствующих бизнес-операций.

## Транзакции и ошибки

Сервисы отделены от репозиториев и S3-адаптера. Репозитории работают через JPA,
получают ID, вызывают flush и refresh для значений DEFAULT из PostgreSQL.
Чтение файлов питомца использует get_pet_files, а не повторяет её SQL в Java.
Схема БД не изменена: по-прежнему 18 таблиц и 110 полей.

Загрузка выполняется внутри транзакции БД. После записи объекта регистрируется
TransactionSynchronization. При rollback, включая откат внешней транзакции
и ошибку сохранения/commit метаданных, новый S3-объект удаляется. При успешном
commit остаются объект и его метаданные. Если результат транзакции неизвестен,
объект сохраняется, чтобы не удалить данные потенциально зафиксированной строки.

S3 и PostgreSQL не участвуют в общей атомарной транзакции. При аварийном
завершении процесса, неоднозначном результате PutObject или недоступности
S3 во время компенсационного удаления возможен объект без метаданных.
Ошибка удаления записывается в журнал с bucket/key; автоматического
периодического сборщика таких объектов сейчас нет.

## Граница с HTTP и авторизацией

HTTP-контроллеры документов реализованы и требуют Bearer JWT после Telegram-входа.
MedicalFileController и BookingDocumentController получают UserPrincipal из
Spring Security и передают его userId в сервисы. Произвольный actorId из
заголовка или тела запроса не используется. Контракт — [auth.md](auth.md)
и [OpenAPI](api/auth-files.openapi.json).

FileDownload и DocumentDownload реализуют AutoCloseable. Контроллеры передают
содержимое через StreamingResponseBody и закрывают поток после передачи.
Сервис возвращает собственные DTO и InputStream, не JPA-сущность в JSON.

Демонстрационные строки из `db/seed.sql` содержат только пример метаданных:
соответствующие passport.pdf и фотографии не загружаются в SeaweedFS seed-скриптом.

## Документация провайдеров

- [SeaweedFS: S3 API](https://github.com/seaweedfs/seaweedfs/wiki/Amazon-S3-API)
- [SeaweedFS: учётные данные](https://github.com/seaweedfs/seaweedfs/wiki/S3-Credentials)
- [AWS SDK: настройка endpoint](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/endpoint-config.html)
