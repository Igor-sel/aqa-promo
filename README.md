## AQA Promo — Full-Stack Java Test Automation Framework

[![Full-Stack QA Automation CI](https://github.com/Igor-sel/aqa-promo/actions/workflows/ci.yml/badge.svg)](https://github.com/Igor-sel/aqa-promo/actions/workflows/ci.yml)
[![Allure Report](https://img.shields.io/badge/Allure%20Report-View%20Online-brightgreen?logo=qameta&logoColor=white)](https://igor-sel.github.io/aqa-promo/)

Демонстрационный фреймворк автоматизированного тестирования полного цикла (**UI + REST API + PostgreSQL**) на стеке **Java 21**. Проект построен по принципам чистой архитектуры без хардкода с полностью изолированным тестовым стендом в **Docker Compose** и автоматическим прогоном в **GitHub Actions**.

## Стек проекта
* **Java 21** (Eclipse Temurin LTS) + **Maven**
* **JUnit 5** & **AssertJ** — организация тестов и выразительные проверки
* **REST Assured** & **Jackson** — тестирование REST API и маппинг DTO-моделей на базе Java `record`
* **Selenide 7.19.4** — UI-автоматизация и работа с локаторами
* **PostgreSQL 16 (Docker)** & **JDBC** — интеграционные тесты и контроль целостности данных в БД
* **PostgREST (Docker)** — локальный REST API поверх таблиц PostgreSQL для E2E-сценариев
* **Awaitility** — ожидание асинхронных событий без `Thread.sleep`
* **SoftAssertions (AssertJ)** — сбор всех ошибок за один прогон
* **Allure Report** & **GitHub Pages** — интерактивная отчётность с автоматической публикацией после прогона в CI
* **Lombok** — сокращение шаблонного кода

---

## Структура проекта

### Корневые файлы и инфраструктура
* `docker-compose.yml` — оркестрация локального стенда (`erp-postgres` + `erp-api`) с `healthcheck`
* `docker/init.sql` — DDL/DML-скрипт автоматического создания и наполнения таблиц (`suppliers`, `purchase_orders`, `payments`) при первом старте БД
* `.github/workflows/ci.yml` — CI/CD-пайплайн (поднятие Docker-стенда -> прогон тестов -> генерация и публикация HTML-отчёта Allure)
* `pom.xml` — зависимости Maven и конфигурация сборки

### Фреймворк автотестов (`src/test/java/org/aqa/promo`)
* `BaseApiTest.java` — базовый класс для API-тестов (единая спецификация `RestAssured`, универсальные обёртки `send(...)` и логирование шагов в Allure)
* `BaseUiTest.java` — базовый класс для UI-тестов (наследуется от `BaseApiTest`, настраивает `Selenide` и `AllureSelenide`)
* `config.ConfigProvider` — потокобезопасный Singleton для чтения `config.properties` и переопределения параметров через системные свойства (`-Dkey=val`)
* `constants` — типизированные `Enum` для HTTP-статусов (`HttpStatus`) и API-эндпоинтов с методами и описаниями (`ApiEndpoint`)
* `models` — неизменяемые DTO-модели на базе Java `record` (`PostDto`, `SupplierDto`, `PurchaseOrderDto`, `PaymentDto`) с явным JSON-контрактом (`@JsonProperty`) и мапперами `fromResultSet(ResultSet)`
* `utils` — JDBC-клиент (`DbClient`) и реестр параметризованных SQL-запросов (`SqlQueries`)
* `tests.api` — API и негативные тесты (`PostsApiTest`, `PurchaseOrdersApiTest`, `PaymentsApiTest`, `NegativeApiTest`, `SoftAssertionsDemoTest`)
* `tests.db` — интеграционные тесты работы с БД (`DbConnectionTest`, `PaymentsDbTest`)
* `tests.e2e` — сквозные E2E-тесты API + БД (`SuppliersE2eTest`, `PaymentsE2eTest`, `AwaitilityDemoTest`)
* `tests.ui` — UI-тесты на Selenide (`LoginUiTest`)
* `ui.pages` — Page Object Model (`BasePage`, `LoginPage`, `InventoryPage`)
* `ui.components` — переиспользуемые Page Components (`Header`, `InventoryItem`)
* `src/test/resources/config.properties.example` — шаблон конфигурации окружения (скопировать в `config.properties` перед локальным запуском)

---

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
| **Page Object Model** | `ui.pages.*` | Инкапсуляция локаторов и действий; методы возвращают следующий Page Object |
| **Page Component** | `ui.components.Header`, `ui.components.InventoryItem` | Переиспользуемые блоки: шапка с корзиной, карточка товара |
| **Изоляция тестовых данных** | `SuppliersE2eTest`, `PaymentsE2eTest` | Создание → проверка → удаление в `finally`; уникальные данные через `System.currentTimeMillis()` |
| **Awaitility** | `AwaitilityDemoTest` | Ожидание асинхронного появления данных в БД без `Thread.sleep` |
| **SoftAssertions** | `SoftAssertionsDemoTest` | Сбор всех ошибок за один прогон вместо падения на первой |
| **Ожидания без `Thread.sleep`** | Awaitility, Selenide | Явные ожидания вместо фиксированных пауз |

### Покрытие по слоям

| Слой | Класс | Что проверяет |
|:---|:---|:---|
| **API (PostgREST)** | `PurchaseOrdersApiTest` | Фильтрация по статусу, поставщику, сумме (`eq.`, `gte.`) |
| **API (PostgREST)** | `PaymentsApiTest` | Фильтрация по статусу, заказу, `is.null`; создание платежа |
| **API (внешний)** | `PostsApiTest` | CRUD на JSONPlaceholder — демо работы с внешним API |
| **API (SoftAssertions)** | `SoftAssertionsDemoTest` | Множественные проверки коллекции платежей за один прогон |
| **DB (JDBC)** | `DbConnectionTest` | SELECT поставщика по ID |
| **DB (JDBC)** | `PaymentsDbTest` | Агрегации: `SUM` успешных платежей, `COUNT` по статусу, `order_id IS NULL` |
| **E2E (API + DB)** | `tests.e2e.SuppliersE2eTest` | Создать через API → проверить в БД → удалить → проверить отсутствие |
| **E2E (API + DB)** | `tests.e2e.PaymentsE2eTest` | Создать платёж → проверить в БД → удалить → проверить отсутствие |
| **E2E (Awaitility)** | `AwaitilityDemoTest` | Ожидание появления платежа в БД после API-создания |
| **Негативные** | `NegativeApiTest` | 409 (UNIQUE, FK, `ON DELETE RESTRICT`), 400 (`CHECK`), 200 + `[]` (PostgREST-специфика) |
| **UI (Selenide + POM)** | `LoginUiTest` | Логин, негативный логин (locked user), добавление товара в корзину через Page Object и Page Component |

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