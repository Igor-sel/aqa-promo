# AQA Promo — Full-Stack Java Test Automation Framework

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
* `models` — неизменяемые DTO-модели на базе Java `record` (`PostDto`, `SupplierDto`) с константами полей и мапперами `fromResultSet(ResultSet)`
* `utils` — JDBC-клиент (`DbClient`) и реестр параметризованных SQL-запросов (`SqlQueries`)
* `tests.api` — API и сквозные E2E-тесты (`PostsApiTest`, `SuppliersE2eTest`)
* `tests.db` — интеграционные тесты работы с БД (`DbConnectionTest`)
* `tests.ui` — UI-тесты на Selenide (`LoginUiTest`)
* `src/test/resources/config.properties.example` — шаблон конфигурации окружения (скопировать в `config.properties` перед локальным запуском)

---

## Подготовка окружения перед запуском тестов (Docker Compose)

Убедитесь, что **Docker Desktop** запущен (статус `Engine running`).

### 1. Подготовка конфига и запуск локального стенда (PostgreSQL + PostgREST API)
Выполняется из корня проекта:

* **Создать рабочий конфиг из шаблона** (один раз при клонировании):
  ```bash
  cp src/test/resources/config.properties.example src/test/resources/config.properties
  ```
* **Поднять весь стенд в фоне** (БД + API; при первом запуске автоматически накатит `docker/init.sql`):
  ```bash
  docker compose up -d --wait
  ```
* **Остановить контейнеры** (с сохранением данных в volume `pgdata`):
  ```bash
  docker compose stop
  ```
* **Полностью пересоздать стенд с чистого листа** (сбросить БД и заново выполнить `docker/init.sql`):
  ```bash
  docker compose down -v && docker compose up -d --wait
  ```

### 2. Параметры локальных сервисов
* **REST API Base URL:** `http://localhost:3000` (эндпоинты: `/suppliers`, `/purchase_orders`, `/payments`)
* **PostgreSQL Host / Port:** `localhost:5432`
* **Database / Schema:** `erp_db` / `public`
* **Username / Password:** `qa_user` / `qa_pass`
* **JDBC URL:** `jdbc:postgresql://localhost:5432/erp_db`

---

## Шпаргалка по горячим клавишам IntelliJ IDEA

### Генерация и шаблоны кода

| Сочетание / Команда         | Описание                                                                                          |
|:----------------------------|:--------------------------------------------------------------------------------------------------|
| `Alt + Insert`              | Меню генерации (`Constructor`, `Getter`, `Setter`, `equals/hashCode`, `toString`)                 |
| `psvm` + `Tab`              | Создает метод `main` `public static void main(String[] args)`                                     |
| `main` + `Tab`              | Аналогично, как и в строке выше:<br>Создает метод `main` `public static void main(String[] args)` |
| `sout` + `Tab`              | `System.out.println()`                                                                            |
| `soutv` + `Tab`             | Печать переменной с её именем (`System.out.println("var = " + var);`)                             |
| `переменная.sout` + `Tab`   | Оборачивает переменную в `System.out.println(...)`                                                |
| `/**` + `Enter` над методом | Генерация Javadoc с тегами `@param` и `@return`                                                   |

### Навигация и рефакторинг

| Сочетание / Команда                      | Описание |
|:-----------------------------------------| :--- |
| `Ctrl + V`, либо `paste` на папке пакета | Создание `.java` файла с именем класса из буфера обмена |
| `Alt + Enter`                            | Быстрое исправление ошибок и подсказки IDEA |
| `Ctrl + Alt + L`                         | Выравнивание форматирования и отступов (`Reformat Code`) |
| `Shift + F6`                             | Умное переименование файла, класса, переменной или пакета (`Rename`) |
| `F6`                                     | Перемещение класса или пакета (`Move`) |
| `Ctrl + Shift + F` / `Ctrl + Shift + R`  | Поиск / массовая замена по всему проекту |
| `Ctrl + Shift + T`                       | Быстрое создание JUnit-теста или переход между классом и его тестом |

### Сборка, настройки и Git

| Сочетание / Команда | Описание |
| :--- | :--- |
| `Ctrl + Alt + S` | Настройки IDE (`Settings`) |
| `Ctrl + Alt + Shift + S` | Структура проекта и выбор JDK (`Project Structure`) |
| `Ctrl + F9` (или зеленый молоток) | Компиляция проекта (`Build Project`) |
| `Ctrl + K` / `Ctrl + Shift + K` | Подготовка коммита (`Commit`) / отправка в репозиторий (`Push`) |

### Быстрое создание JUnit-тестов (`src/test/java`)

1. Открой тестируемый класс, поставь курсор на его имя и нажми **`Alt + Enter`** -> **`Create Test`** (или горячую клавишу **`Ctrl + Shift + T`**).
2. В открывшемся окне убедись, что выбрана библиотека **JUnit 5** и задано имя класса с суффиксом `Test` (например, `SuppliersE2eTest`), затем нажми **OK**.
3. IDEA автоматически создаст зеркальный пакет в директории `src/test/java` и сгенерирует шаблон тестового класса.
