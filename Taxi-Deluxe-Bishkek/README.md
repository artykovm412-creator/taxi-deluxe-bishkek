# Такси Deluxe — Бишкек

Проект сохраняет прежний браузерный демо-интерфейс `index.html` и добавляет Java 17 / Maven HTTP-сервер, SQLite-хранилище и API. В IntelliJ IDEA откройте папку с `pom.xml`, дождитесь импорта Maven и запустите `kg.deluxe.taxi.Main.main()`. По умолчанию сервер работает на `http://localhost:8080`, база создаётся как `taxi_deluxe.db` в рабочей папке. `PORT` и `TAXI_DB` можно задать переменными окружения.

Для запуска из терминала: `mvn -q package`, затем запустите `kg.deluxe.taxi.Main` из Maven/IDEA (для запуска собранного JAR с зависимостями используйте Maven exec plugin или IDEA). Тесты запускаются командой `mvn test`, требуемая проверка сборки: `mvn -q -DskipTests package`.

## Демо-аккаунты

- Клиент: `+996 555 111 111` / `1234`
- Водитель: `+996 700 222 222` / `1234` (демо-водитель одобрен и доступен сразу)
- Администратор: `admin` / `admin`

Пользователи и тарифы добавляются при первом запуске через `INSERT OR IGNORE`. Миграции используют `CREATE TABLE IF NOT EXISTS` и проверяемые `ALTER TABLE ADD COLUMN`, не удаляют старые записи. Для сохранения существующей базы укажите прежний файл через `TAXI_DB`.

## API

Все JSON-маршруты находятся под `/api`. Вход возвращает токен; передавайте его как `Authorization: Bearer <token>`.

- `POST /api/auth/login`, `/api/auth/register`, `/api/auth/sms/request`, `/api/auth/sms/verify`
- `POST /api/fare/quote`; `GET/POST /api/orders`, `GET /api/orders/{id}`, `POST /api/orders/{id}/status`, `/review`, `/messages`, `/call`
- `POST /api/driver/online`, `POST /api/driver/location`, `GET /api/driver/orders`, `/stats`, `POST /api/driver/payouts`
- `GET /api/admin/dashboard`, `/users`, `/drivers/pending`, `/orders`, `/tariffs`; approve/reject заявок: `POST /api/admin/drivers/{id}/approve|reject`
- `GET/PATCH /api/profile`; `GET/POST /api/addresses`, `/search-history`, `/payments`, `/wallet`, `/payouts`, `/complaints`, `/notifications`
- `GET /api/places?q=...` — локальные подсказки популярных мест; `POST /api/uploads?filename=avatar.jpg` — загрузка файла (тело запроса — байты файла, максимум 5 МБ; требуется Bearer-токен)
- `POST /api/webhooks/payment` — демонстрационный callback платежного провайдера
- `GET /api/health`

Загрузка пользовательских файлов можно разместить в локальной папке `uploads/`; файлы доступны через `/uploads/{имя}`. Демо SMS-код печатается в консоль и возвращается в ответе API. Для реальных SMS и платежей нужно подключить провайдера и проверку подписи webhook.

## Ограничения

Интерфейс синхронизируется с SQLite через API polling каждые 2 секунды; при сетевой недоступности он продолжает работу на `localStorage` и пытается восстановить соединение. Для нескольких сессий в одном браузере токен хранится в `sessionStorage`. Старые локальные заказы клиента однократно переносятся в SQLite при первом входе.

При открытии HTML как файла нет GPS/внешнего геокодирования; встроенная SVG-карта Бишкека остаётся офлайн-фолбэком. Подсказки мест используют встроенный список; подключение Nominatim и OSM tiles требует настройки внешних API. SMS, онлайн-платёж, push и WebSocket/SSE остаются демо-заглушками; обмен работает через polling. Пароли предназначены для локальной демонстрации: перед публичным запуском добавьте хеширование паролей, HTTPS, rate limit и проверку прав на каждый объект.
