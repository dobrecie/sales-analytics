# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

«Аналитика продаж» is a coursework project: a web app for evaluating sales managers' performance (deals pipeline, sales plans, plan/fact analysis, reports). It has a Spring Boot backend in `backend/` and a React SPA in `frontend/`. All UI text, validation messages, README and commit messages are in **Russian** (ru-RU locale); keep it that way. README.md is the full user/developer documentation (Russian). Update it when behavior, endpoints, config or tests change.

## Commands

```bash
# Everything in Docker (app on :8080, API on :9090, pgAdmin on :5050)
docker compose --profile app up -d --build
docker compose --profile app down        # add -v to wipe the DB (demo data is re-seeded)

# Dev mode: DB in Docker, code locally (JDK 21, Node 20+)
docker compose up -d                      # postgres + pgadmin only
cd backend && ./mvnw spring-boot:run      # :9090
cd frontend && npm install && npm run dev # :5173, Vite proxies /api → :9090

# Backend tests (need a running Docker: integration tests use Testcontainers postgres:17)
cd backend && ./mvnw test
./mvnw test -Dtest=KpiCalculatorTest              # single class
./mvnw test -Dtest=KpiServiceTest#methodName      # single method

# Frontend checks (no test runner; lint + type-check/build are the gate)
cd frontend && npm run lint && npm run build
```

If no local JDK, the backend tests can run in a container:
`docker run --rm -v "$PWD":/app -v "$HOME/.m2":/root/.m2 -v /var/run/docker.sock:/var/run/docker.sock -e TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal -w /app maven:3.9-eclipse-temurin-21 mvn -B test` (from `backend/`).

Test accounts are `admin`, `head`, `manager`, `petrov`, `sidorova` and `kozlov`; every one uses the password `password123`.

## Stack specifics that matter

- **Backend:** Spring Boot 4 (Jackson 3, Hibernate 7) on Java 21. Uses Lombok, JJWT 0.12 (HS512, 8h tokens) and Flyway. Package is `by.bsuir.sales`. Testcontainers 2.x: imports are `org.testcontainers.postgresql.PostgreSQLContainer` and `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`.
- **Frontend:** React 19, Vite, TypeScript, **antd 6** (not 5), TanStack Query 5, Recharts 3, dayjs (`ru` locale and the quarterOfYear plugin). Use the antd v6 API:
  - Alert `title`
  - Modal `destroyOnHidden`
  - Select `showSearch={{ optionFilterProp }}`
  - Timeline item `content`
  - Divider `titlePlacement`
  - `List` is deprecated; use Flex instead.

## Architecture

### Roles and access
Roles are `ADMIN` (users and reference data), `HEAD` (everything about sales) and `MANAGER` (only own deals and KPIs). Access is enforced in **three layers**; keep them consistent when adding endpoints or pages:
1. `config/SecurityConfig` URL rules (`/api/admin/**`, `/api/dashboard|analysis|reports|plans/**`, `/api/deals|manager/**`). Reference-data GETs are open to any authenticated user; their writes use `@PreAuthorize`.
2. Services check ownership through `security/CurrentUserService` (`requireCurrentManager`, `checkManagerAccess`). A manager must never reach another manager's data, even by guessing ids.
3. Frontend: `App.tsx` `RoleGuard` routes plus role-specific menus in `components/MainLayout.tsx`. Each role's home page is set in `auth/homePath.ts`.

`JwtAuthenticationFilter` reloads the user from the DB on every request, so blocking or changing a role takes effect immediately. The frontend `AuthProvider` re-syncs the session from `GET /api/profile` every minute, on window focus, and after any 403. That event is `SESSION_CHECK_EVENT`, dispatched from `api/apiClient.ts`.

A `User` with role MANAGER has a separate `Manager` row (department, position, `isActive`). Deals, plans and KPIs reference `Manager`, not `User`. `UserService.syncManager` keeps the two in sync:
- on create or role change to MANAGER, the `Manager` row is created and activated;
- blocking the user deactivates it;
- an inactive manager can't create deals.

### KPI calculation (core domain)
All formulas live in `service/KpiCalculator` (static, unit-tested):
- revenue is the sum of **won** deals by `closedDate` within the period;
- conversion is won ÷ (won + lost) for deals closed in the period;
- avg check is revenue ÷ won;
- new deals are counted by `createdDate`.

Plan status is SUCCESS at ≥100%, WARNING at ≥80%, and DANGER below that.

`KpiService`, `AnalysisService`, `ReportService` and `PlanService` load data with JOIN FETCH repository queries (`findRelevantForPeriod`, `findOverlappingPeriod`) and compute everything in memory. `open-in-view=false`, so any lazy association used outside a transaction must be fetched in the query. Reading services are `@Transactional(readOnly = true)`.

How reports bucket the period:
- `ReportService.buckets` splits it into months, quarters or years.
- Each `Bucket` has cut bounds (`start`/`end`) used for the fact, and full calendar bounds (`fullStart`/`fullEnd`) used to find plans. This keeps the current month's plan when the period ends today.
- Totals completion counts only rows that have a plan.

### Deals
`DealService` must write `deal_stage_history` on **create and on every stage change**, including `fromStage`, author and comment.
- Moving a deal to a final stage sets `closedDate`; moving it back to an open stage clears it.
- A new deal starts at the first non-final stage (lowest `order_index`).
- Overlapping plans for the same manager and KPI type are rejected with 409.

### Errors and validation
`exception/GlobalExceptionHandler` turns every error into `{code, message, field}` (`dto/ApiError`):
- `BusinessException` carries the status, code and field;
- `NotFoundException` becomes 404;
- `@Valid` failures fill in `field`.

The frontend maps `field` back onto form items via `utils/errors.ts` (`getErrorField`/`getErrorMessage`).

Dates that must not be in the future use `validation/@NotFutureDate` (one day of tolerance), not `@PastOrPresent`. The browser sends its local date while a server in Docker may be in UTC. The JVM default timezone is set in `SalesAnalyticsApplication.main` from `APP_TIMEZONE` (default `Europe/Minsk`).

### Database
The schema is owned by Flyway (`db/migration/V1__init_schema.sql`, `V2__extend_schema.sql`). Hibernate runs with `ddl-auto=validate`, so every entity change needs a **new** migration `V3__...`. Never edit an applied migration; that breaks existing DBs with a checksum mismatch.

Seed data comes from two classes:
- `config/DataInitializer` (Order 1) always ensures admin, head and manager exist.
- `config/DemoDataInitializer` (Order 2) seeds about 200 deals, 4 managers and plans. It uses a fixed `Random(2026)` and runs only if user `petrov` doesn't exist yet. It is disabled with `DEMO_DATA=false`.

### Frontend conventions
- **Server data:** every API call goes through TanStack Query (`useQuery`/`useMutation`). API modules live in `src/api/`; all query keys are in `api/queryKeys.ts`. After mutating deals, plans or reference data, invalidate `kpiDependentKeys`, because dashboard, analysis, reports and KPI all derive from them.
- **Types:** shared types are in `src/types/index.ts`; import them with `import type`.
- **Pages:** lazy-loaded in `App.tsx`.
- **Shared modules:** constants and helpers live in separate `.ts` files (`utils/labels.ts`, `auth/AuthContext.ts`, `components/deals/stageUtils.ts`). This keeps the eslint `react-refresh` rule happy; don't add eslint-disable comments.
- **Formatting:**
  - money and percentages use `utils/format.ts`, with a non-breaking space before «р.» and «%» and a comma as the decimal separator;
  - number inputs use `numberInputFormat`;
  - dates go to the API as `YYYY-MM-DD` via `toApiDate`.
- **Locale overrides:** antd's `ru_RU` locale is patched in `main.tsx`, so Modal/Popconfirm OK buttons read «Сохранить»/«Да».
- **List pages:** show load failures with `components/QueryError`.

### Backend conventions
- DTOs are Java records, **one per file** in `dto/`.
- Entity IDs are `Integer`.
- Entity ↔ DTO mapping goes in `service/Mappers`.

## Config
Environment overrides are read in `application.properties`:
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `JWT_SECRET` (≥64 bytes), `JWT_EXPIRATION`
- `CORS_ORIGINS`
- `DEMO_DATA`, `APP_TIMEZONE`
- `SERVER_PORT`

In Docker, `frontend/nginx.conf` serves the SPA and proxies `/api` to `backend:9090`.
