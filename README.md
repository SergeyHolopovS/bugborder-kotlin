# 🐞 Bug Border

![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)

Bug Border — REST API для распределения и закрытия баг-репортов. Проект построен на Kotlin и Spring Boot, использует PostgreSQL, JWT-аутентификацию через защищённые cookies и документируется через OpenAPI/Swagger.

## Возможности

- автоматическая инициализация первого администратора;
- тестовые баг-репорты в dev-режиме;
- вход пользователей и управление ими через администратора;
- access и refresh JWT в `HttpOnly` cookies;
- ротация refresh-токена и logout;
- роли `TESTER`, `RESOLVER` и `ADMIN`;
- создание, просмотр, назначение и завершение баг-репортов;
- пагинация списка багов;
- единый формат ошибок API;
- CSRF-защита для cookie-аутентификации;
- Swagger UI и OpenAPI JSON;
- запуск приложения и PostgreSQL через Docker Compose.

## Быстрый запуск

Нужны только Docker и Docker Compose.

```bash
docker compose up --build
```

После успешного запуска доступны:

| Сервис | Адрес |
|---|---|
| API | <http://localhost:8080> |
| Swagger UI | <http://localhost:8080/swagger-ui.html> |
| OpenAPI JSON | <http://localhost:8080/v3/api-docs> |
| Health check | <http://localhost:8080/actuator/health> |
| PostgreSQL | `localhost:5432` |

При первом запуске приложение создаёт администратора и один раз выводит его случайный пароль в лог:

```bash
docker compose logs app | grep 'Bootstrap administrator created'
```

Email по умолчанию — `admin@bugborder.local`. Сохраните пароль сразу: в базе находится только BCrypt-хеш, и при следующих запусках пароль повторно не выводится.

Остановка:

```bash
docker compose down
```

Удаление контейнеров вместе с данными PostgreSQL:

```bash
docker compose down -v
```

## Аутентификация

После входа сервер устанавливает две cookies:

| Cookie | Назначение | Путь | По умолчанию |
|---|---|---|---|
| `access_token` | Доступ к защищённым endpoint’ам | `/` | 15 минут |
| `refresh_token` | Выпуск новой пары токенов | `/api/auth` | 30 дней |

Обе cookies имеют флаги `HttpOnly` и `SameSite=Strict`. В production необходимо включить `Secure` через `JWT_COOKIE_SECURE=true` и использовать HTTPS.

Поскольку браузер отправляет cookies автоматически, изменяющие запросы защищены CSRF-токеном:

1. Выполнить `GET /api/auth/csrf`.
2. Взять значение `XSRF-TOKEN` из cookie или поле `token` ответа.
3. Передать его в заголовке `X-XSRF-TOKEN` для `POST` и `DELETE` запросов.

Swagger UI выполняет этот шаг автоматически через настроенный request interceptor.

### Вход bootstrap-администратора

```bash
curl -i \
  -c cookies.txt \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "admin@bugborder.local",
    "password": "PASSWORD_FROM_APPLICATION_LOG"
  }' \
  http://localhost:8080/api/auth/login
```

### Получение CSRF-токена

```bash
CSRF_TOKEN=$(curl -s -b cookies.txt -c cookies.txt \
  http://localhost:8080/api/auth/csrf | jq -r '.token')
```

### Создание баг-репорта

```bash
curl -i \
  -b cookies.txt \
  -H 'Content-Type: application/json' \
  -H "X-XSRF-TOKEN: $CSRF_TOKEN" \
  -d '{
    "name": "Broken login form",
    "description": "Submit button does not react to a click",
    "tags": ["auth", "frontend"],
    "strength": "HIGH",
    "type": "REST"
  }' \
  http://localhost:8080/api/bugs
```

## Роли и права

| Операция | TESTER | RESOLVER | ADMIN |
|---|:---:|:---:|:---:|
| Создание баг-репорта | ✅ | — | ✅ |
| Просмотр багов | ✅ | ✅ | ✅ |
| Взять баг в работу | — | ✅ | ✅ |
| Завершить баг | — | ✅ | ✅ |
| Удалить баг | — | — | ✅ |
| Создавать и удалять пользователей | — | — | ✅ |

Публичной регистрации нет. Первый `ADMIN` создаётся автоматически, а последующих пользователей с любой ролью создаёт администратор через `POST /api/users`.

## Основные endpoint’ы

### Пользователи и аутентификация

| Метод | Endpoint | Описание |
|---|---|---|
| `POST` | `/api/auth/login` | Вход и установка JWT cookies |
| `POST` | `/api/auth/refresh` | Ротация access и refresh токенов |
| `POST` | `/api/auth/logout` | Очистка JWT cookies |
| `GET` | `/api/auth/csrf` | Получение CSRF-токена |
| `POST` | `/api/users` | Создание пользователя администратором |
| `DELETE` | `/api/users/{id}` | Удаление пользователя |

### Баг-репорты

| Метод | Endpoint | Описание |
|---|---|---|
| `POST` | `/api/bugs` | Создать баг-репорт |
| `GET` | `/api/bugs/{id}` | Получить баг по UUID |
| `GET` | `/api/bugs?page=0&size=20` | Получить страницу багов |
| `POST` | `/api/bugs/{id}/claim` | Перевести `OPEN → IN_PROGRESS` |
| `POST` | `/api/bugs/{id}/complete` | Перевести `IN_PROGRESS → COMPLETED` |
| `DELETE` | `/api/bugs/{id}` | Удалить баг |

Максимальный размер страницы — 100 элементов.

## Конфигурация

Docker Compose поддерживает следующие переменные окружения:

| Переменная | Значение по умолчанию | Описание |
|---|---|---|
| `APP_PORT` | `8080` | Порт приложения на хосте |
| `SPRING_PROFILES_ACTIVE` | `dev` | Активный Spring-профиль; dev добавляет тестовые баг-репорты |
| `POSTGRES_DB` | `bugborder` | Имя базы данных |
| `POSTGRES_USER` | `bugborder` | Пользователь PostgreSQL |
| `POSTGRES_PASSWORD` | `bugborder` | Пароль PostgreSQL |
| `POSTGRES_PORT` | `5432` | Порт PostgreSQL на хосте |
| `JPA_DDL_AUTO` | `update` | Режим генерации схемы Hibernate |
| `JWT_SECRET` | development secret | Ключ подписи JWT, минимум 32 байта |
| `JWT_COOKIE_SECURE` | `false` | Отправлять JWT cookies только через HTTPS |
| `BOOTSTRAP_ADMIN_ENABLED` | `true` | Включить создание первого администратора |
| `BOOTSTRAP_ADMIN_EMAIL` | `admin@bugborder.local` | Email bootstrap-администратора |
| `BOOTSTRAP_ADMIN_NAME` | `Bootstrap Admin` | Имя bootstrap-администратора |

Для локальной настройки скопируйте пример и измените секреты:

```bash
cp .env.example .env
```

Содержимое `.env`:

```dotenv
POSTGRES_PASSWORD=change-me
JWT_SECRET=replace-with-at-least-32-random-bytes
JWT_COOKIE_SECURE=false
BOOTSTRAP_ADMIN_EMAIL=admin@example.com
BOOTSTRAP_ADMIN_NAME=System Administrator
```

В production не используйте значения по умолчанию. Установите сильные секреты, `JWT_COOKIE_SECURE=true`, HTTPS и управляемые миграции базы данных вместо автоматического `ddl-auto=update`.

Профиль `dev` используется по умолчанию и при первом запуске добавляет шесть тестовых баг-репортов с разными статусами, приоритетами и типами. Повторные запуски не создают дубликаты. Для окружения без тестовых данных укажите другой профиль, например `SPRING_PROFILES_ACTIVE=prod`.

## Локальная разработка без Docker

Требования:

- JDK 21;
- PostgreSQL 17+;
- запущенная база `bugborder`.

```bash
export DB_URL=jdbc:postgresql://localhost:5432/bugborder
export DB_USERNAME=bugborder
export DB_PASSWORD=bugborder
export JWT_SECRET=replace-with-at-least-32-random-bytes

./gradlew bootRun
```

Тесты:

```bash
./gradlew test
```

HTML-отчёт после запуска находится в `build/reports/tests/test/index.html`.

## Тестирование по Waterfall

Тестирование организовано по каскадной методологии Waterfall: следующий уровень начинается после фиксации требований и успешного завершения предыдущего. Это делает результат каждого этапа проверяемым и сохраняет связь между бизнес-требованием, сценарием и автоматизированным тестом.

### Этапы

1. **Анализ требований.** Зафиксированы операции с багами, жизненный цикл `OPEN → IN_PROGRESS → COMPLETED`, роли, правила доступа, JWT cookies, отсутствие публичной регистрации и создание первого администратора.
2. **Проектирование тестов.** Для каждого требования определены позитивные сценарии, граничные значения и ожидаемые ошибки. Тесты разделены на модульный, интеграционный и системный уровни.
3. **Модульное тестирование.** Use case’ы проверяются изолированно с in-memory репозиториями; JWT, cookies и bootstrap администратора — без запуска Spring-контекста.
4. **Интеграционное тестирование.** JPA-адаптеры запускаются с Hibernate и изолированной H2 в режиме совместимости с PostgreSQL. Проверяются сущности, enum, коллекция тегов, запросы и пагинация.
5. **Системное и приёмочное тестирование.** Полный Spring-контекст и `MockMvc` проверяют HTTP-контракты, аутентификацию через cookie, CSRF и ролевую авторизацию от контроллера до базы.
6. **Регрессия и выпуск.** Все уровни запускаются одной командой. Изменение допускается к сборке только при прохождении полного набора без падений и пропущенных тестов.

### Матрица трассируемости

| Требование | Уровень | Автоматизированная проверка |
|---|---|---|
| Создание, получение и удаление багов | Unit + API | `BugUseCasesTest`, `ApiAcceptanceTest` |
| Нормализация полей и обязательные значения | Unit | `BugUseCasesTest` |
| Переходы `OPEN → IN_PROGRESS → COMPLETED` | Unit + JPA + API | `BugUseCasesTest`, `PersistenceIntegrationTest`, `ApiAcceptanceTest` |
| Пагинация и лимит страницы | Unit + JPA + API | `BugUseCasesTest`, `PersistenceIntegrationTest`, `ApiAcceptanceTest` |
| Создание пользователей и уникальность email | Unit + API | `UserUseCasesTest`, `ApiAcceptanceTest` |
| Удаление пользователей | Unit | `UserUseCasesTest` |
| Роли `TESTER`, `RESOLVER`, `ADMIN` | JPA + API | `PersistenceIntegrationTest`, `ApiAcceptanceTest` |
| Вход и обработка неверных credentials | Unit + API | `UserUseCasesTest`, `ApiAcceptanceTest` |
| Выпуск, проверка и ротация JWT | Unit | `JwtSecurityTest` |
| `HttpOnly`/`SameSite` cookies и их очистка | Unit + API | `JwtSecurityTest`, `ApiAcceptanceTest` |
| Запрет анонимного доступа и публичной регистрации | API | `ApiAcceptanceTest` |
| Единственный bootstrap-администратор со случайным паролем | Unit | `AdminInitializerTest` |
| JPA-маппинг пользователей, багов, тегов и enum | Integration | `PersistenceIntegrationTest` |
| Загрузка конфигурации приложения | Smoke | `BugborderApplicationTests` |

### Структура набора

```text
src/test
├── kotlin/com/sergeyholopov/bugborder
│   ├── bug/application/                  # unit-тесты bug use case'ов
│   ├── user/application/                 # unit-тесты user use case'ов
│   ├── user/infrastructure/security/     # JWT, cookies, bootstrap admin
│   ├── infrastructure/                   # JPA integration
│   ├── ApiAcceptanceTest.kt              # системные HTTP-сценарии
│   └── BugborderApplicationTests.kt      # smoke-тест контекста
└── resources/application-test.yaml       # изолированный test-профиль
```

Текущий набор содержит 24 теста: 17 модульных и security-тестов, 2 JPA-интеграционных, 4 API-приёмочных и 1 smoke-тест контекста. Тестовый профиль отключает bootstrap-администратора и Swagger, использует отдельный JWT secret и пересоздаёт in-memory базу, поэтому тесты не изменяют локальную PostgreSQL.

### Критерии приёмки

- все тесты завершились успешно, без `failed`, `aborted` и `skipped`;
- ожидаемые бизнес-ошибки проверены типизированными исключениями или HTTP-статусами;
- защищённые операции проверены как для разрешённых, так и для запрещённых ролей;
- тесты повторяемы и не зависят от порядка запуска или существующих данных;
- перед production-релизом дополнительно выполняется smoke-прогон Docker Compose с PostgreSQL, поскольку H2 не полностью воспроизводит особенности PostgreSQL.

Запуск отдельного этапа:

```bash
./gradlew test --tests '*BugUseCasesTest'
./gradlew test --tests '*PersistenceIntegrationTest'
./gradlew test --tests '*ApiAcceptanceTest'
```

Сборка executable JAR:

```bash
./gradlew bootJar
java -jar build/libs/app.jar
```

## Архитектура

Проект разделён по функциональным модулям и слоям:

```text
src/main/kotlin/com/sergeyholopov/bugborder
├── bug
│   ├── application/usecase   # add, claim, complete, delete, get, getAll
│   ├── domain                # Bug, enums и порт репозитория
│   ├── infrastructure        # JPA entity и Spring Data adapter
│   └── presentation          # REST controller
├── user
│   ├── application/usecase   # login, createUser, deleteUser
│   ├── domain                # User и порт репозитория
│   ├── infrastructure        # JPA, Spring Security, JWT и cookies
│   └── presentation          # REST controller
└── share
    ├── config                # OpenAPI
    └── exceptions            # BasicException и GlobalExceptionHandler
```

Application-слой работает через доменные интерфейсы. Infrastructure реализует хранение и security, а presentation преобразует HTTP-запросы в команды use case’ов.

## Технологии

- Kotlin 2.4;
- Java 21;
- Spring Boot 4.2;
- Spring Security 7;
- Spring Data JPA / Hibernate;
- PostgreSQL 17;
- springdoc-openapi / Swagger UI;
- Gradle Kotlin DSL;
- Docker Compose.

## Формат ошибок

Все ожидаемые ошибки наследуются от `BasicException` и обрабатываются глобально:

```json
{
  "timestamp": "2026-12-18T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "code": "BUG_NOT_FOUND",
  "message": "Bug with identifier ... was not found",
  "path": "/api/bugs/..."
}
```

Ошибки валидации, авторизации, конфликтов и отсутствующих сущностей возвращают соответствующие HTTP-статусы без раскрытия внутренних stack trace.
