# Telegram-вход и защищённые документы

## Контракт

Выбран Telegram Login Widget (legacy signed data): https://core.telegram.org/widgets/login-legacy.
Это подписанный объект виджета сайта, не Mini App initData и не OIDC ID token.
Маршрут входа модуля Auth на общем порту 8080 доступен без JWT:

`POST /api/auth/telegram`, Content-Type: application/json:

```json
{
  "telegram": {
    "id": "123456789",
    "first_name": "Иван",
    "auth_date": "1797100000",
    "hash": "64 hex characters from Telegram"
  },
  "email": "owner@example.com",
  "phone": "+79001234567"
}
```

telegram передаётся без изменения полученных от виджета полей; допустимы также
last_name, username и photo_url. id и auth_date передаются строками. Подпись
проверяется до поиска или изменения пользователя. Данные действуют 5 минут;
время сервера и auth_date сравниваются в UTC. Вход не вызывает Telegram Bot API.

Ответ 200: accessToken, tokenType=Bearer, expiresIn (секунды), user (UserData).
Существующему пользователю не нужны email/phone; переданные контакты не изменяют
его профиль. Для нового пользователя оба контакта обязательны. Их отсутствие
даёт 409 с code=registration_required; frontend запрашивает контакты и повторяет
вход с ещё действующими Telegram-данными. До этого строка users не создаётся.
Новые пользователи всегда OWNER. Совпадение email/phone с чужим профилем даёт
409 и не связывает чужой профиль с Telegram. Привязка Telegram к существующему
персоналу выполняется администратором в БД, не публичным маршрутом регистрации.

Ошибки: 400 — неверный формат; 401 — недействительная/просроченная подпись;
409 — нужны контакты или конфликт уникальности; 503 — бот не настроен.
Секреты, подписи и токены не должны попадать в журналы запросов.

`GET /api/auth/me` — собственный профиль по Bearer JWT.
JWT содержит внутренний user_id в sub, issuer, audience, iat, exp и token_use=access.
Используется HS256 с общим случайным ключом не короче 32 байт. Срок — 30 минут.
Единая цепочка Spring Security проверяет подпись, issuer, audience, срок и назначение токена.
Роль берётся заново из users при каждом запросе: изменение роли действует сразу.
Удалённый пользователь получает 401. is_banned остаётся ограничением бизнес-операций
в существующей БД, а не запретом чтения своей медицинской информации.
Refresh-токены и серверное аннулирование отдельных JWT сейчас не вводятся.

## Документы

Для всех следующих маршрутов обязателен `Authorization: Bearer <accessToken>`.
actorId определяется из проверенного токена; заголовки X-User-Id и поля actorId
не используются. Права на питомца и бронь проверяют существующие сервисы.

Модуль Medical (общий порт 8080):

| Метод | Путь | Результат |
| --- | --- | --- |
| POST | `/api/medical/cards/{cardId}/files` | multipart/form-data, часть file (DOCX до 10 MiB); 201 StoredFileData |
| GET | `/api/medical/pets/{petId}/files` | 200 список StoredFileData через get_pet_files |
| GET | `/api/medical/files/{fileId}/content` | 200 содержимое файла с Content-Disposition: attachment |

Модуль Payment (общий порт 8080):

| Метод | Путь | Результат |
| --- | --- | --- |
| POST | `/api/payments/bookings/{bookingId}/documents` | multipart: file (PDF), documentType, documentNumber, необязательный paymentId; 201 BookingDocumentData |
| GET | `/api/payments/bookings/{bookingId}/documents` | 200 список BookingDocumentData |
| GET | `/api/payments/documents/{documentId}/content` | 200 содержимое PDF с Content-Disposition: attachment |

Общие ошибки: 401 — JWT отсутствует/неверен; 403 — нет прав; 404 — запись/объект
не найдены; 400 — неверный файл/параметры; 409 — конфликт метаданных;
413 — превышение лимита; 503 — хранилище недоступно. Ошибки представлены ProblemDetail.
Допускается CORS для явно настроенных frontend origins, без cookie-аутентификации.

В модуле Booking публичны GET каталогов категорий, номеров и услуг,
GET `/api/catalog/availability` и POST `/api/bookings/quote`.
Питомцы, бронирования и управление каталогами требуют JWT;
подробные правила — в [booking.md](booking.md).

## Настройка

В корневом .env нужны JWT_SECRET (Base64 от случайных минимум 32 байт) и
TELEGRAM_BOT_TOKEN (токен своего бота). Настройки едины для приложения;
TELEGRAM_BOT_TOKEN использует модуль Auth. В .env.example секреты пустые.
Для страницы также нужен `TELEGRAM_BOT_USERNAME`: username того же бота без `@`.
Пример генерации ключа в PowerShell:

```powershell
[Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(64))
```

У своего бота через BotFather настройте домен виджета командой /setdomain.
Frontend на `/` использует Login Widget и передаёт его callback в POST входа.
`GET /api/auth/config` публично возвращает username бота, время действия подписи
и флаг доступности Telegram. Токен бота и JWT_SECRET в ответ не включаются.
При `registration_required` страница запрашивает email/телефон и повторяет запрос
с исходными подписанными данными. После входа показывается `/success`.
Подробности запуска и ngrok — [frontend.md](frontend.md).
Новый Telegram Login OIDC использует другой протокол и этим маршрутом не принимается.
Настоящий вход конкретного пользователя требует настроенного бота и виджета;
локальные проверки синтетической подписи этого не заменяют.

Переопределения: JWT_ISSUER, JWT_AUDIENCE, JWT_TTL, TELEGRAM_AUTH_MAX_AGE,
CORS_ALLOWED_ORIGINS (список через запятую). После изменения ключа перезапустите
приложение: ранее выданные JWT перестанут проходить проверку.
