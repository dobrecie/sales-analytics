# Аналитика продаж

**Курсовой проект:** «Разработка аналитического приложения для оценки эффективности работы менеджеров по продажам».

Веб-приложение, в котором руководитель отдела продаж контролирует показатели менеджеров, ставит планы продаж,
анализирует отклонение факта от плана и формирует отчёты, а менеджеры ведут свои сделки по воронке и видят
личные KPI.

---

## Содержание

1. [Возможности](#1-возможности)
2. [Роли пользователей](#2-роли-пользователей)
3. [Стек технологий](#3-стек-технологий)
4. [Быстрый старт](#4-быстрый-старт)
5. [Тестовые учётные записи и демо-данные](#5-тестовые-учётные-записи-и-демо-данные)
6. [Структура проекта](#6-структура-проекта)
7. [Архитектура backend](#7-архитектура-backend)
8. [База данных](#8-база-данных)
9. [Как считаются KPI](#9-как-считаются-kpi)
10. [REST API](#10-rest-api)
11. [Безопасность](#11-безопасность)
12. [Архитектура frontend](#12-архитектура-frontend)
13. [Тесты](#13-тесты)
14. [Конфигурация](#14-конфигурация)
15. [Соответствие требованиям](#15-соответствие-требованиям)
16. [Частые проблемы](#16-частые-проблемы)

---

## 1. Возможности

| Раздел | Что умеет |
|---|---|
| **Аналитическая панель** | KPI отдела за период (выручка, успешные/проигранные/новые сделки, конверсия, средний чек), динамика по месяцам, воронка продаж, рейтинг менеджеров |
| **Сделки** | Создание, редактирование, удаление; перевод по воронке одной кнопкой «→» или на любой этап с комментарием; история изменений этапов; фильтры и поиск |
| **Планы продаж** | Планы на месяц / квартал / год / произвольный период по любому KPI; факт и % выполнения считаются автоматически; запрет пересекающихся планов |
| **Анализ план/факт** | Таблица «Менеджер / Показатель / План / Факт / Отклонение / % выполнения» с цветовой индикацией, сводка и график по менеджерам, фиксация результатов в историю расчётов |
| **Отчёты** | Помесячный, поквартальный, годовой отчёт по всем менеджерам или одному; итоговая строка; экспорт в CSV (открывается в Excel) |
| **Показатели менеджера** | Личные KPI, график динамики, прогресс выполнения своих планов |
| **Справочники** | Клиенты, менеджеры (привязка к подразделению), подразделения, этапы воронки, виды KPI |
| **Учётные записи** | Создание и редактирование пользователей, назначение ролей, блокировка/разблокировка |
| **Профиль** | Смена ФИО, email и пароля |

---

## 2. Роли пользователей

| Роль | Код | Доступные разделы |
|---|---|---|
| Администратор | `ADMIN` | Учётные записи, Справочники, Профиль |
| Руководитель отдела | `HEAD` | Аналитическая панель, Сделки (все), Планы, Анализ, Показатели менеджеров, Отчёты, Клиенты, Профиль |
| Менеджер | `MANAGER` | Мои показатели, Мои сделки (только свои), Клиенты, Профиль |

Ограничения проверяются **на backend** (Spring Security + проверки в сервисах), а на frontend лишь скрываются
недоступные пункты меню. Менеджер не может получить чужую сделку или чужие KPI, даже подставив id в запрос.

---

## 3. Стек технологий

**Backend**

- Java 21, Spring Boot 4.0.10 (Web MVC, Data JPA, Security, Validation)
- Hibernate 7, PostgreSQL 17, Flyway (миграции)
- JWT (библиотека JJWT 0.12, алгоритм HS512, срок жизни 8 часов)
- Lombok, Maven (wrapper `mvnw` в комплекте)
- JUnit 5, Mockito, AssertJ, Testcontainers

**Frontend**

- React 19 + TypeScript, Vite 8
- Ant Design 6 (локаль `ru_RU`) + @ant-design/icons
- React Router 7, TanStack Query 5, Axios
- Recharts 3 (графики), Day.js (даты, локаль `ru`)

**Инфраструктура:** Docker Compose (PostgreSQL, pgAdmin, опционально — backend и frontend в контейнерах).

---

## 4. Быстрый старт

### Вариант А — всё в Docker одной командой

Нужен только Docker Desktop.

```bash
docker compose --profile app up -d --build
```

| Что | Адрес |
|---|---|
| Приложение | http://localhost:8080 |
| REST API | http://localhost:9090/api |
| pgAdmin | http://localhost:5050 (admin@sales.com / admin) |

Остановить: `docker compose --profile app down`. Удалить и данные БД: `docker compose --profile app down -v`.

### Вариант Б — режим разработки (БД в Docker, код локально)

Нужны: Docker, **JDK 21**, **Node.js 20+**.

```bash
# 1. База данных (из корня проекта)
docker compose up -d

# 2. Backend — http://localhost:9090
cd backend
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run

# 3. Frontend — http://localhost:5173 (в новом терминале)
cd frontend
npm install
npm run dev
```

Vite проксирует все запросы `/api/*` на `http://localhost:9090`, поэтому открывать нужно http://localhost:5173.

При первом запуске backend:

1. Flyway создаёт таблицы и заполняет справочники (`V1__init_schema.sql`, `V2__extend_schema.sql`).
2. `DataInitializer` создаёт пользователей `admin`, `head`, `manager`.
3. `DemoDataInitializer` наполняет БД демо-данными (только если сделок ещё нет).

### Подключение к БД через pgAdmin

http://localhost:5050 → *Add New Server* → Host `postgres` (если pgAdmin в Docker) или `localhost`, порт `5432`,
БД `sales_analytics`, пользователь/пароль `postgres` / `postgres`.

---

## 5. Тестовые учётные записи и демо-данные

Пароль у всех: **`password123`**. На странице входа есть кнопки для быстрой подстановки.

| Логин | Роль | ФИО |
|---|---|---|
| `admin` | Администратор | Администратор Системы |
| `head` | Руководитель отдела | Ковалёв Сергей Николаевич |
| `manager` | Менеджер | Иванов Иван Петрович |
| `petrov` | Менеджер | Петров Алексей Викторович |
| `sidorova` | Менеджер | Сидорова Анна Сергеевна |
| `kozlov` | Менеджер | Козлов Дмитрий Андреевич |

**Демо-данные** (генерируются с фиксированным зерном, всегда одинаково): 4 менеджера в 2 подразделениях,
10 клиентов, ~200 сделок за последние 12 месяцев с полной историей этапов, помесячные планы по выручке и
количеству успешных сделок за 6 месяцев и квартальный план по конверсии. Плановые значения подобраны вокруг
фактических, поэтому в анализе есть и выполненные, и проваленные планы.

Отключить демо-данные: переменная окружения `DEMO_DATA=false`. Пересоздать БД с нуля: `docker compose down -v`.

---

## 6. Структура проекта

```
sales-analytics/
├── docker-compose.yml            # PostgreSQL + pgAdmin; профиль app — ещё backend и frontend
├── README.md
│
├── backend/                      # Spring Boot приложение
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/by/bsuir/sales/
│       │   ├── SalesAnalyticsApplication.java
│       │   ├── config/           # SecurityConfig, DataInitializer, DemoDataInitializer
│       │   ├── security/         # JwtService, JwtAuthenticationFilter, AuthUser, CurrentUserService
│       │   ├── controller/       # REST-контроллеры (по одному на ресурс)
│       │   ├── service/          # Бизнес-логика; KpiCalculator — формулы KPI
│       │   ├── repository/       # Spring Data JPA репозитории (JOIN FETCH-запросы)
│       │   ├── entity/           # JPA-сущности (11 таблиц)
│       │   ├── dto/              # DTO запросов/ответов (Java records, по одному на файл)
│       │   └── exception/        # NotFoundException, BusinessException, GlobalExceptionHandler
│       ├── main/resources/
│       │   ├── application.properties
│       │   └── db/migration/     # V1__init_schema.sql, V2__extend_schema.sql
│       └── test/java/by/bsuir/sales/
│           ├── TestcontainersConfiguration.java
│           ├── SalesAnalyticsApplicationTests.java
│           ├── controller/AuthControllerIntegrationTest.java
│           └── service/          # KpiCalculatorTest, KpiServiceTest
│
└── frontend/                     # React SPA
    ├── Dockerfile, nginx.conf    # сборка и раздача через nginx (профиль app)
    ├── vite.config.ts            # порт 5173, прокси /api → :9090
    └── src/
        ├── main.tsx              # ConfigProvider (ru_RU), QueryClient, dayjs ru
        ├── App.tsx               # маршруты, ролевые ограничения, lazy-загрузка страниц
        ├── types/index.ts        # TypeScript-типы всех DTO
        ├── api/                  # axios-клиент и функции запросов; queryKeys — ключи кэша
        ├── auth/                 # AuthContext, AuthProvider, ProtectedRoute/RoleGuard, homePath
        ├── components/           # MainLayout, KpiCards, PeriodPicker, Completion, модалки
        │   ├── deals/            # форма сделки, смена этапа, история
        │   ├── plans/            # форма плана
        │   └── references/       # вкладки справочников
        ├── pages/                # страницы (Dashboard, Deals, Plans, Analysis, Reports, Kpi, ...)
        └── utils/                # форматирование чисел/дат, периоды, CSV-экспорт, ошибки API
```

---

## 7. Архитектура backend

Классическая трёхслойная архитектура:

```
HTTP → JwtAuthenticationFilter → Controller → Service → Repository → PostgreSQL
                                     │            │
                                   DTO (@Valid)  KpiCalculator (чистые формулы)
```

- **Controller** — только принимает запрос, валидирует DTO (`@Valid`) и вызывает сервис. Доступ по ролям
  задаётся в `SecurityConfig` (по префиксу URL) и `@PreAuthorize` (для отдельных методов).
- **Service** — бизнес-правила и транзакции. Все читающие методы помечены `@Transactional(readOnly = true)`.
- **Repository** — Spring Data JPA. Связанные сущности подгружаются через `JOIN FETCH`, чтобы не было
  N+1 запросов и `LazyInitializationException` (`spring.jpa.open-in-view=false`).
- **KpiCalculator** — статические формулы KPI без обращения к БД; легко тестируются.
- **GlobalExceptionHandler** — превращает исключения в единый JSON `{code, message, field}`.

### Ключевые бизнес-правила

- Новая сделка создаётся на первом промежуточном этапе воронки (минимальный `order_index` среди незавершающих).
- Каждая смена этапа (и создание сделки) пишется в `deal_stage_history`: с какого этапа, на какой, кто, когда, комментарий.
- Переход на завершающий этап ставит дату закрытия (по умолчанию сегодня), возврат на открытый этап её сбрасывает.
- Менеджер создаёт сделки только на себя и работает только со своими сделками; руководитель — со всеми.
- Планы одного менеджера по одному показателю не могут пересекаться по периоду (HTTP 409).
- Создание пользователя с ролью `MANAGER` автоматически создаёт запись в `managers`.
- Нельзя удалить используемые записи справочников (клиента со сделками, этап со сделками, KPI с планами и т.д.).
- Администратор не может заблокировать сам себя или снять с себя роль администратора.

---

## 8. База данных

Схема создаётся миграциями Flyway; Hibernate только проверяет соответствие (`ddl-auto=validate`).

| Таблица | Назначение |
|---|---|
| `roles` | Роли: ADMIN, HEAD, MANAGER |
| `users` | Учётные записи (логин, BCrypt-хеш пароля, ФИО, email, роль, активность) |
| `departments` | Подразделения |
| `managers` | Менеджеры: связь `user → department`, должность, дата приёма |
| `clients` | Клиенты (название, УНП, контакты, ответственный менеджер) |
| `deal_stages` | Этапы воронки (порядок, признаки «завершающий» и «успешный») |
| `deals` | Сделки (клиент, менеджер, этап, сумма, даты создания и закрытия) |
| `deal_stage_history` | История смены этапов (`from_stage_id` → `stage_id`, кто и когда) |
| `kpi_types` | Виды показателей: REVENUE, WON_COUNT, CONVERSION, AVG_CHECK, NEW_DEALS |
| `sales_plans` | Планы: менеджер, показатель, плановое значение, период |
| `kpi_results` | Зафиксированные расчёты KPI (кнопка «Зафиксировать» на странице анализа) |

Начальная воронка: *Квалификация → Коммерческое предложение → Переговоры → Успешно закрыта / Проиграна*.

**Миграции:**

- `V1__init_schema.sql` — таблицы, индексы, справочники.
- `V2__extend_schema.sql` — колонка `from_stage_id`, проверка периода плана, KPI AVG_CHECK и NEW_DEALS, индексы.

Новую миграцию добавляйте файлом `V3__описание.sql`. **Уже применённые миграции не редактируйте**: Flyway
сверяет их контрольные суммы.

---

## 9. Как считаются KPI

Все расчёты находятся в `backend/.../service/KpiCalculator.java`. Для периода `[начало; конец]`:

| Показатель | Код | Формула |
|---|---|---|
| Выручка | `REVENUE` | Сумма сделок, **успешно закрытых** в периоде (по дате закрытия) |
| Успешные сделки | `WON_COUNT` | Количество сделок, успешно закрытых в периоде |
| Новые сделки | `NEW_DEALS` | Количество сделок, **созданных** в периоде |
| Конверсия, % | `CONVERSION` | Успешные / (успешные + проигранные) × 100 (среди закрытых в периоде) |
| Средний чек | `AVG_CHECK` | Выручка / количество успешных сделок |

**Выполнение плана (FR-6):** факт считается строго за период самого плана.

- % выполнения = факт / план × 100
- Отклонение = факт − план
- Статус: **≥ 100 %** — выполнен (зелёный), **80–99 %** — близко к плану (жёлтый), **< 80 %** — не выполнен (красный).

**Отчёты:** период разбивается на месяцы/кварталы/годы (крайние интервалы обрезаются по границам периода).
«План по выручке» в строке — сумма планов по выручке, целиком попадающих в интервал. Итоговый процент
выполнения считается только по интервалам, где был план.

---

## 10. REST API

Базовый адрес: `http://localhost:9090/api`. Все запросы, кроме входа, требуют заголовок
`Authorization: Bearer <token>`. Даты передаются в формате `YYYY-MM-DD`.

### Аутентификация и профиль

| Метод | URL | Роль | Описание |
|---|---|---|---|
| POST | `/auth/login` | все | Вход. Тело `{login, password}` → `{token, userId, login, fullName, role, managerId}` |
| GET | `/profile` | любая | Данные текущего пользователя |
| PUT | `/profile` | любая | `{fullName, email, currentPassword?, newPassword?}` |

### Учётные записи (ADMIN)

| Метод | URL | Описание |
|---|---|---|
| GET | `/admin/users` | Список пользователей |
| POST | `/admin/users` | Создать `{login, password, fullName, email, role, departmentId?, position?}` |
| PUT | `/admin/users/{id}` | Изменить `{fullName, email, role, password?, departmentId?, position?}` |
| PATCH | `/admin/users/{id}/toggle-active` | Заблокировать / разблокировать |

### Сделки (HEAD — все, MANAGER — только свои)

| Метод | URL | Описание |
|---|---|---|
| GET | `/deals?managerId=` | Список (фильтр по менеджеру — только для HEAD) |
| GET | `/deals/{id}` | Одна сделка |
| POST | `/deals` | Создать `{name, clientId, amount, managerId?, createdDate?}` |
| PUT | `/deals/{id}` | Изменить (те же поля) |
| DELETE | `/deals/{id}` | Удалить вместе с историей |
| PATCH | `/deals/{id}/stage` | Сменить этап `{stageId, comment?, closedDate?}` |
| GET | `/deals/{id}/history` | История этапов |

### Планы, аналитика, отчёты (HEAD)

| Метод | URL | Описание |
|---|---|---|
| GET | `/plans?periodStart=&periodEnd=&managerId=` | Планы, пересекающиеся с периодом, с фактом и % выполнения |
| POST / PUT / DELETE | `/plans`, `/plans/{id}` | `{managerId, kpiTypeId, planValue, startDate, endDate}` |
| GET | `/dashboard?periodStart=&periodEnd=` | Данные аналитической панели (по умолчанию — с начала года) |
| GET | `/analysis?periodStart=&periodEnd=&managerId=` | План/факт, отклонения, сводка по менеджерам |
| GET | `/analysis/snapshots` | Сохранённые расчёты KPI |
| POST | `/analysis/snapshots?periodStart=&periodEnd=` | Зафиксировать KPI всех активных менеджеров |
| DELETE | `/analysis/snapshots/{id}` | Удалить запись расчёта |
| GET | `/reports?type=monthly\|quarterly\|yearly&managerId=&periodStart=&periodEnd=` | Отчёт |

### Личные KPI (HEAD — любого, MANAGER — свои)

| Метод | URL | Описание |
|---|---|---|
| GET | `/manager/{managerId}/kpi?periodStart=&periodEnd=` | KPI, помесячная динамика, планы менеджера |

### Справочники

| URL | Чтение | Изменение |
|---|---|---|
| `/clients` | все | создание/редактирование — все роли; удаление — ADMIN, HEAD |
| `/departments` | все | ADMIN |
| `/deal-stages` | все | ADMIN |
| `/kpi-types` | все | ADMIN |
| `/managers?activeOnly=` | все | `PUT /managers/{id}` — ADMIN |

### Формат ошибок

```json
{ "code": "VALIDATION_ERROR", "message": "Сумма должна быть больше нуля", "field": "amount" }
```

| HTTP | code | Когда |
|---|---|---|
| 400 | `VALIDATION_ERROR`, `BUSINESS_ERROR`, `BAD_REQUEST` | Некорректные данные, нарушение бизнес-правила |
| 401 | `UNAUTHORIZED`, `BAD_CREDENTIALS` | Нет/просрочен токен; неверный логин или пароль |
| 403 | `FORBIDDEN`, `ACCOUNT_BLOCKED` | Недостаточно прав; учётная запись заблокирована |
| 404 | `NOT_FOUND` | Запись не найдена |
| 409 | `CONFLICT` | Дубликат, пересечение планов, удаление используемой записи |

Пример через curl:

```bash
TOKEN=$(curl -s -X POST localhost:9090/api/auth/login -H 'Content-Type: application/json' \
  -d '{"login":"head","password":"password123"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')
curl -s "localhost:9090/api/analysis?periodStart=2026-10-01&periodEnd=2026-12-31" -H "Authorization: Bearer $TOKEN"
```

---

## 11. Безопасность

- **SEC-1** — пароли хранятся только как BCrypt-хеш (`BCryptPasswordEncoder`).
- **SEC-2** — пароль и хеш не возвращаются ни в одном ответе: DTO не содержат этих полей; в контексте
  безопасности хранится облегчённый `AuthUser`, а не сущность.
- **SEC-3** — JWT (HS512, 8 часов) передаётся в заголовке `Authorization: Bearer`. Сессий на сервере нет (stateless).
- **SEC-4** — администратор блокирует учётные записи. Фильтр при каждом запросе проверяет активность
  пользователя и берёт роль из БД, поэтому блокировка и смена роли действуют сразу, без ожидания истечения токена.
- При неверном логине и при неверном пароле возвращается одно и то же сообщение, чтобы нельзя было узнать,
  существует ли логин.
- CORS разрешён только для адресов из `app.cors.allowed-origins`.

> Секрет JWT в `application.properties` предназначен для учебного стенда. В реальной эксплуатации задайте
> переменную окружения `JWT_SECRET` (не короче 64 символов).

---

## 12. Архитектура frontend

- **Маршрутизация** (`App.tsx`): `ProtectedRoute` пускает только вошедших, `RoleGuard` ограничивает разделы по
  ролям, `/` перенаправляет на стартовую страницу роли. Страницы подгружаются лениво (`React.lazy`).
- **Сессия** (`auth/`): токен и данные пользователя хранятся в `localStorage`. Axios-перехватчик добавляет
  `Authorization` к каждому запросу и при ответе 401 выполняет выход.
- **Работа с API**: все запросы идут через TanStack Query (`useQuery` / `useMutation`). Ключи кэша собраны
  в `api/queryKeys.ts`; после изменения сделок и планов инвалидируются все зависящие от них данные (дашборд,
  анализ, отчёты).
- **Типы**: все DTO описаны в `src/types/index.ts` и совпадают с Java-records backend.
- **Ошибки**: `utils/errors.ts` извлекает `message` из ответа `{code, message, field}`. Если указан `field`,
  ошибка подсвечивается прямо у поля формы.
- **Локализация**: Ant Design `ru_RU`, Day.js `ru`, числа и деньги форматируются через `Intl.NumberFormat('ru-RU')`.
- **CSV-экспорт** (`utils/csv.ts`): разделитель `;`, BOM и десятичная запятая, чтобы файл корректно
  открывался в русском Excel.

Команды:

```bash
npm run dev      # dev-сервер с hot reload
npm run build    # проверка типов + production-сборка в dist/
npm run lint     # ESLint
npm run preview  # просмотр production-сборки
```

---

## 13. Тесты

```bash
cd backend
./mvnw test
```

Для тестов нужен запущенный Docker: интеграционные тесты сами поднимают PostgreSQL 17 через Testcontainers
(БД из `docker compose` для них не нужна).

| Тест | Тип | Что проверяет |
|---|---|---|
| `KpiCalculatorTest` | unit | Формулы KPI, учёт дат закрытия, деление на ноль, статусы выполнения, помесячная динамика |
| `KpiServiceTest` | unit (Mockito) | Расчёт факта плана по своему менеджеру, сборка дашборда и рейтинга, валидация периода |
| `AuthControllerIntegrationTest` | интеграционный | Вход, отсутствие пароля в ответе, 401/400/403, ролевой доступ по JWT |
| `SalesAnalyticsApplicationTests` | интеграционный | Поднимается контекст, применяются миграции, сущности совпадают со схемой |

---

## 14. Конфигурация

`backend/src/main/resources/application.properties`. Любое значение можно переопределить переменной окружения:

| Переменная | По умолчанию | Назначение |
|---|---|---|
| `SERVER_PORT` | `9090` | Порт backend |
| `DB_URL` | `jdbc:postgresql://localhost:5432/sales_analytics` | Адрес БД |
| `DB_USERNAME` / `DB_PASSWORD` | `postgres` / `postgres` | Учётные данные БД |
| `JWT_SECRET` | учебный ключ | Секрет подписи JWT (≥ 64 байт) |
| `JWT_EXPIRATION` | `28800000` | Срок жизни токена, мс (8 ч) |
| `CORS_ORIGINS` | `http://localhost:5173` | Разрешённые источники (через запятую) |
| `DEMO_DATA` | `true` | Создавать демо-данные при пустой БД |

---

## 15. Соответствие требованиям

| Требование | Реализация |
|---|---|
| FR-1. Три роли с разным набором функций | `SecurityConfig`, `@PreAuthorize`, `CurrentUserService`; меню и маршруты по ролям |
| FR-2. Вход по логину/паролю с JWT | `AuthController`, `AuthService`, `JwtService`, `JwtAuthenticationFilter` |
| FR-3. Руководитель видит аналитику по всем менеджерам | `/dashboard`, `/analysis`, страница «Показатели менеджеров» |
| FR-4. Редактирование профиля | `/profile`, `ProfilePage` |
| FR-5. Руководитель создаёт планы на период | `/plans`, `PlansPage`, `PlanFormModal` |
| FR-6. Автоматический расчёт выполнения плана | `KpiService.evaluatePlans`, поля `factValue`/`completionPercent` в `PlanDto` |
| FR-7. Менеджер управляет своими сделками | `/deals` (CRUD + `PATCH /stage`), `DealsPage`, история в `deal_stage_history` |
| FR-8. Расчёт KPI: выручка, кол-во сделок, конверсия, средний чек | `KpiCalculator`, `KpiCards` |
| FR-9. Отклонение факта от плана | `/analysis`, `AnalysisPage` с цветовой индикацией |
| FR-10. Отчёты за период с экспортом | `/reports`, `ReportsPage`, экспорт CSV |
| SEC-1. BCrypt | `SecurityConfig.passwordEncoder` |
| SEC-2. Пароль не возвращается | DTO без пароля, `AuthUser` в контексте безопасности; проверено тестом |
| SEC-3. JWT в `Authorization: Bearer` | `apiClient.ts` (перехватчик), `JwtAuthenticationFilter` |
| SEC-4. Блокировка учётных записей | `PATCH /admin/users/{id}/toggle-active`; фильтр отклоняет заблокированных |

---

## 16. Частые проблемы

| Симптом | Решение |
|---|---|
| `Connection refused` к БД при старте backend | Не запущен PostgreSQL: `docker compose up -d`, проверьте `docker ps` |
| Порт 5432 уже занят | Остановите локальный PostgreSQL или поменяйте порт в `docker-compose.yml` и `DB_URL` |
| `FlywayValidateException: checksum mismatch` | Была изменена уже применённая миграция. Пересоздайте БД (`docker compose down -v`) или верните файл |
| `Schema-validation: missing column` | БД создана старой версией проекта; пересоздайте: `docker compose down -v && docker compose up -d` |
| На frontend «Сервер недоступен» | Backend не запущен на 9090 или фронт открыт не через `npm run dev` (нет прокси) |
| После входа сразу выкидывает на /login | Токен истёк или учётная запись заблокирована — войдите снова / разблокируйте под admin |
| `./mvnw: Permission denied` | `chmod +x mvnw` |
| Тесты падают с `Could not find a valid Docker environment` | Запустите Docker Desktop: он нужен Testcontainers |
