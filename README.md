# AQA Promo — Full-Stack Java Test Automation Framework

[![Full-Stack QA Automation CI](https://github.com/Igor-sel/aqa-promo/actions/workflows/ci.yml/badge.svg)](https://github.com/Igor-sel/aqa-promo/actions/workflows/ci.yml)
[![Allure Report](https://img.shields.io/badge/Allure%20Report-View%20Online-brightgreen?logo=qameta&logoColor=white)](https://igor-sel.github.io/aqa-promo/)

## Что демонстрирует проект

Проект построен как демонстрационный фреймворк для полного цикла тестирования: **UI + REST API + PostgreSQL** с изолированным стендом в Docker Compose и автоматическим прогоном в CI.

### Архитектура и паттерны

| Паттерн / приём | Где | Зачем |
|:---|:---|:---|
| **Singleton** | `ConfigProvider` | Потокобезопасное чтение конфигурации с приоритетом: `-D` → env → `config.properties` |
| **Enum с поведением** | `ApiEndpoint`, `HttpStatus` | Типизированные эндпоинты и статусы; `getStepTitle()` формирует заголовок шага Allure |
| **Перегрузка методов** | `BaseApiTest.send(...)` — 6 вариантов | Единая точка отправки HTTP-запроса: с телом, с заголовками, с query/path-параметрами, на внешний baseUri |
| **Factory Method** | `SupplierDto.fromResultSet`, `PurchaseOrderDto.fromResultSet`, `PaymentDto.fromResultSet` | Маппинг `ResultSet` → DTO без дублирования |
| **Java records** | Все DTO | Неизменяемые модели с компактным синтаксисом |
| **Явный JSON-контракт** | `@JsonProperty` на всех полях DTO | Маппинг camelCase ↔ snake_case; аннотация отражает реальный контракт API, а не стиль |
| **Изоляция тестовых данных** | `SuppliersE2eTest`, `PaymentsE2eTest` | Создание → проверка → удаление в `finally`; уникальные данные через `System.currentTimeMillis()` |
| **Ожидания без `Thread.sleep`** | Awaitility (в зависимостях), Selenide | Явные ожидания вместо фиксированных пауз |

### Покрытие по слоям

| Слой | Класс | Что проверяет |
|:---|:---|:---|
| **API (PostgREST)** | `PurchaseOrdersApiTest` | Фильтрация по статусу, поставщику, сумме (`eq.`, `gte.`) |
| **API (PostgREST)** | `PaymentsApiTest` | Фильтрация по статусу, заказу, `is.null`; создание платежа |
| **API (внешний)** | `PostsApiTest` | CRUD на JSONPlaceholder — демо работы с внешним API |
| **DB (JDBC)** | `DbConnectionTest` | SELECT поставщика по ID |
| **DB (JDBC)** | `PaymentsDbTest` | Агрегации: `SUM` успешных платежей, `COUNT` по статусу, `order_id IS NULL` |
| **E2E (API + DB)** | `SuppliersE2eTest` | Создать через API → проверить в БД → удалить → проверить отсутствие |
| **E2E (API + DB)** | `PaymentsE2eTest` | Создать платёж → проверить в БД → удалить → проверить отсутствие |
| **Негативные** | `NegativeApiTest` | 409 (UNIQUE, FK, `ON DELETE RESTRICT`), 400 (`CHECK`), 200 + `[]` (PostgREST-специфика) |
| **UI (Selenide)** | `LoginUiTest` | Авторизация на SauceDemo |

### Негативные сценарии

Негатив воспроизводится **реальными данными и реальными запросами** — без моков:

- дубликат `inn` → **409** (UNIQUE constraint)
- `DELETE` поставщика с заказами → **409** (`ON DELETE RESTRICT`)
- `amount = -1` → **400** (`CHECK amount > 0`)
- несуществующий `supplier_id` → **409** (FK)
- невалидный статус заказа → **400** (`CHECK status IN (...)`)
- `GET` несуществующего поставщика → **200 + `[]`** (PostgREST возвращает пустую выборку, а не 404)

Последний кейс — повод для разговора о различии между «REST по учебнику» и PostgREST как query-интерфейсом к таблице.

### Изоляция и чистота данных

- E2E-тесты создают уникальные данные (ИНН через `System.currentTimeMillis()`), проверяют и удаляют в `finally`.
- `docker compose down -v` полностью пересоздаёт стенд с чистого листа (`init.sql` накатывается заново).
- Тесты не зависят от порядка выполнения и не оставляют мусора в БД.

### CI/CD

- GitHub Actions: `docker compose up -d --wait` → `mvn clean test` → генерация Allure HTML → публикация на GitHub Pages.
- Отчёт доступен онлайн: [Allure Report](https://igor-sel.github.io/aqa-promo/).
- Артефакты `allure-results` сохраняются на 7 дней.

### Осознанные ограничения

- **JSONPlaceholder** в `PostsApiTest` — внешняя зависимость; в CI может быть недоступна. Для демо оставлена намеренно; в реальном проекте такие тесты помечались бы `@Tag("external")` и запускались отдельно.
- **BiDi WARN** в Selenide 7.19.4 + Selenium 4.55.0 — известная регрессия Selenium (BiDi инициализируется до применения capabilities). На результат тестов не влияет; для устранения требуется откат Selenium до 4.45.0.
- **Mockito / WireMock** не используются: стенд полностью контролируется (PostgREST + PostgreSQL в Docker), негатив воспроизводится реальными данными. Моки были бы нужны для внешних сервисов, которые нельзя контролировать.

---

## Шпаргалка по горячим клавишам IntelliJ IDEA и Git

Подробная шпаргалка вынесена в отдельный файл: [docs/CHEATSHEET.md](docs/CHEATSHEET.md).