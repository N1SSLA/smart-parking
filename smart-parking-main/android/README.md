# Smart Parking (Android, Java)

Мобильное приложение для системы бронирования парковочных мест.
Нативное Android-приложение на **Java** (XML Views, Material 3), работающее с
`Smart Parking API` (`https://api.smartparking.fun/`).

Проект — часть монорепозитория `N1SSLA/smart-parking` и расположен в каталоге `android/`.
Серверная часть (`server/`) и Raspberry Pi (`pi/`) не изменяются.

## Возможности

- Регистрация и вход (JWT, хранение в EncryptedSharedPreferences).
- Главный экран «Карта парковки»: сетка мест с занятостью, автообновление (~12 с) и pull-to-refresh.
- Бронирование места: занятые интервалы, выбор времени с шагом 30 минут, расчёт стоимости (100 ₽/час).
- «Мои брони»: единый список (запланированные / активные / завершённые) и отмена плановой брони.
- Пополнение баланса (1–10000 ₽).
- Привязка RFID/NFC-карты: сканирование NFC (UID) + ручной ввод как fallback.

## Стек

- Java 17, `minSdk 24`, `targetSdk 34`, AGP 8.5.2 / Gradle 8.7.
- Retrofit 2 + OkHttp + Gson, Material Components 3, RecyclerView, SwipeRefreshLayout, Security Crypto.
- Java 8 time API через core library desugaring.

## Сборка и запуск

1. Открыть каталог `android/` в **Android Studio** (Gradle 8.7, JDK 17).
2. Дать студии синхронизировать Gradle (она создаст/использует wrapper).
3. Запустить конфигурацию `app` на устройстве/эмуляторе.

Адрес API и тариф задаются в `app/build.gradle`:

```groovy
buildConfigField "String", "API_BASE_URL", "\"https://api.smartparking.fun/\""
buildConfigField "int", "PRICE_PER_HOUR", "100"
```

## Структура

```
app/src/main/java/com/smartparking/app/
  data/dto/      модели запросов/ответов
  data/network/  ApiService, ApiClient, AuthInterceptor, обработка ошибок
  data/prefs/    TokenStore (JWT + профиль)
  data/repo/     репозитории
  ui/            экраны, адаптеры
  util/          дата/время, NFC, UI-хелперы
```

## Соответствие эндпоинтам

| Экран | Метод API |
|-------|-----------|
| Вход/регистрация | `POST /api/v1/auth/register`, `POST /api/v1/auth/login` |
| Привязка карты | `POST /api/v1/auth/me/card` |
| Пополнение | `POST /api/v1/auth/me/topup` |
| Карта мест | `GET /api/v1/spots` |
| Интервалы места | `GET /api/v1/spots/{id}/bookings` |
| Бронь / отмена | `POST /api/v1/bookings`, `POST /api/v1/bookings/{id}/cancel` |
| Мои брони | `GET /api/v1/bookings/my` |

Эндпоинты `/device/v1/gate/*` не используются — они предназначены для шлагбаума (Raspberry Pi).

## Ограничения MVP

- В ответе `BookingOut` нет поля `price`, поэтому стоимость считается на клиенте по
  тарифу сервера (100 ₽/час), а баланс после брони/отмены корректируется локально
  (сервер — источник истины). Для точной синхронизации нужен `price` в ответе и
  эндпоинт профиля — сервер на текущем этапе не изменяется.
- Баланс может временно расходиться с сервером после штрафов на выезде через шлагбаум
  (`/device/v1/gate/out`), т.к. в API нет `GET /auth/me`; пересинхронизация — повторный вход.
- Режим «Администратор/статистика» и въезд по QR в текущем API отсутствуют — не реализованы.
- Токен живёт 24 часа; по истечении — повторный вход.
