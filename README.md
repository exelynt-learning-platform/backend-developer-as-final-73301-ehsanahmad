# Resource Booking System

A RESTful Resource Booking System built with **Spring Boot 3 / Java 17**, **Spring
Security + JWT**, **Spring Data JPA**, and **MySQL**. Users can browse resources and
manage their own reservations; administrators have full CRUD access to resources and
all reservations.

- **Resource** — a bookable item (room, vehicle, equipment, ...)
- **Reservation** — a booking for a resource, owned by the user who created it

---

## 1. Requirements

- Java 17+
- Maven 3.9+
- MySQL 8.x (or point `DB_URL` at PostgreSQL-compatible config if preferred — schema is
  generated via Hibernate `ddl-auto`)

---

## 2. Environment variables

**Nothing is hardcoded.** All secrets and connection details are read from the
environment. Copy `.env.example` to `.env` (or export the variables in your shell)
before running.

| Variable | Required | Default | Description |
|---|---|---|---|
| `DB_URL` | No | `jdbc:mysql://localhost:3306/booking_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC` | JDBC connection string |
| `DB_USERNAME` | No | `root` | MySQL username |
| `DB_PASSWORD` | **Yes** | — | MySQL password |
| `JWT_SECRET` | **Yes** | — | Base64 (or plain) signing key, **min 32 bytes**. App refuses to start without it. Generate with `openssl rand -base64 64` |
| `JWT_EXPIRATION_MS` | No | `3600000` (1h) | Token lifetime in ms |
| `SEED_ADMIN_USERNAME` | No | `admin` | ADMIN seed username |
| `SEED_ADMIN_PASSWORD` | **Yes** | — | ADMIN seed password. No default — app fails fast at startup if unset |
| `SEED_USER_USERNAME` | No | `user` | USER seed username |
| `SEED_USER_PASSWORD` | **Yes** | — | USER seed password. No default — app fails fast at startup if unset |
| `SERVER_PORT` | No | `8080` | HTTP port |
| `DDL_AUTO` | No | `update` | Hibernate `ddl-auto` strategy |
| `SHOW_SQL` | No | `false` | Log SQL statements |

> The JWT secret is validated at startup (`JwtUtil.init()`): if it's missing or
> decodes to fewer than 32 bytes, the application throws `IllegalStateException`
> immediately instead of running with a weak key.

---

## 3. Database setup

```sql
CREATE DATABASE booking_db;
```
(or let `createDatabaseIfNotExist=true` in `DB_URL` do it for you). Tables
(`users`, `resources`, `reservations`) are created/updated automatically via
`spring.jpa.hibernate.ddl-auto=update` — no manual migration needed for local dev.

---

## 4. Running the app

```bash
export DB_PASSWORD=your-mysql-password
export JWT_SECRET=$(openssl rand -base64 64)
export SEED_ADMIN_PASSWORD=your-admin-password
export SEED_USER_PASSWORD=your-user-password

mvn spring-boot:run
```

On first boot, `DataSeeder` inserts the ADMIN and USER accounts below **only if the
`users` table is empty** — safe to restart without duplicating them. There is no
hardcoded or default password for either account: `SEED_ADMIN_PASSWORD` and
`SEED_USER_PASSWORD` are required, and the app fails fast at startup if they're
missing or blank.

### Seed users

| Username (default) | Role | Password |
|---|---|---|
| `admin` (`SEED_ADMIN_USERNAME`) | `ADMIN` | set via `SEED_ADMIN_PASSWORD` |
| `user` (`SEED_USER_USERNAME`) | `USER` | set via `SEED_USER_PASSWORD` |

---

## 5. API documentation

Swagger UI: **http://localhost:8080/swagger-ui.html**
OpenAPI JSON: **http://localhost:8080/v3/api-docs**

Click **Authorize** in Swagger UI and paste `Bearer <token>` after logging in.

### Auth

| Method | Endpoint | Access |
|---|---|---|
| POST | `/auth/login` | Public |

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@123"}'
```

### Resources

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/resources` | Any authenticated user |
| GET | `/api/resources/{id}` | Any authenticated user |
| POST | `/api/resources` | **ADMIN only** |
| PUT | `/api/resources/{id}` | **ADMIN only** |
| DELETE | `/api/resources/{id}` | **ADMIN only** |

### Reservations

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/reservations` | Any authenticated user (creates under their own identity) |
| GET | `/api/reservations` | USER sees only their own; ADMIN sees all |
| GET | `/api/reservations/{id}` | Owner or ADMIN |
| PUT | `/api/reservations/{id}/status` | Owner may only cancel a `PENDING` reservation; ADMIN may set any status |
| DELETE | `/api/reservations/{id}` | Owner may delete only their own `PENDING` reservation; ADMIN may delete any |

**Query params for `GET /api/reservations`:**
- `status` — `PENDING` \| `CONFIRMED` \| `CANCELLED`
- `minPrice`, `maxPrice` — decimal
- `page` (default `0`), `size` (default `20`, max `100`)
- `sort` — `field,direction`, e.g. `price,desc`. **Whitelisted fields only:**
  `id`, `price`, `startTime`, `endTime`, `status`. Anything else returns
  `400 Bad Request` instead of a server error.

---

## 6. Security design notes (issues fixed from the previous review)

1. **JWT secret is no longer hardcoded.** It's read exclusively from the `jwt.secret`
   property, itself backed by the `JWT_SECRET` env var with **no fallback default**.
   `JwtUtil` validates the key is present and ≥32 bytes at startup and fails fast
   otherwise. See `JwtUtilTest` for regression coverage.

2. **Sort parameters are validated against a whitelist** (`SortUtils.buildSort`)
   before ever reaching `Sort.by(...)`/Hibernate. An unknown field now returns a
   clean `400 Bad Request` with a helpful message, instead of an unhandled
   `InvalidDataAccessApiUsageException` (500) at query-execution time. See
   `ReservationSortValidationTest`.

3. **Resource update/delete is protected by two independent layers**, not just
   `SecurityConfig`:
   - URL-based rules in `SecurityConfig` (`HttpMethod.PUT/POST/DELETE` on
     `/api/resources/**` → `hasRole("ADMIN")`)
   - Explicit `@PreAuthorize("hasRole('ADMIN')")` on the controller methods
     themselves (`ResourceController`), enforced via `@EnableMethodSecurity`

   If either layer were ever misconfigured, the other still blocks non-admins.
   See `ResourceControllerSecurityTest`.

4. **Seed passwords have no default value either.** `SEED_ADMIN_PASSWORD` and
   `SEED_USER_PASSWORD` must be supplied explicitly — `DataSeeder` throws
   `IllegalStateException` at startup if either is missing/blank, so the app can
   never boot with a well-known default credential silently active.

5. **Reservation ownership is never trusted from client input.** The `ReservationRequest`
   DTO has no `userId` field at all — the owner is always resolved from
   `SecurityContextHolder` (the validated JWT principal), both on create and on every
   ownership check in `ReservationService`. See `ReservationOwnershipTest`.

---

## 7. Project structure

```
src/main/java/com/exelynt/booking/
  config/       SecurityConfig, DataSeeder, OpenApiConfig
  security/     JwtUtil, JwtAuthenticationFilter, UserPrincipal,
                CustomUserDetailsService, SecurityUtils,
                RestAuthenticationEntryPoint, RestAccessDeniedHandler
  controller/   AuthController, ResourceController, ReservationController
  service/      AuthService, ResourceService, ReservationService
  entity/       User, BookableResource, Reservation, Role, ReservationStatus
  repository/   UserRepository, ResourceRepository, ReservationRepository
  dto/request/  LoginRequest, ResourceRequest, ReservationRequest, ReservationStatusUpdateRequest
  dto/response/ LoginResponse, ResourceResponse, ReservationResponse, PageResponse, ErrorResponse
  exception/    GlobalExceptionHandler, ResourceNotFoundException, ForbiddenOperationException
  util/         SortUtils, ReservationSpecifications
```

---

## 8. Running tests

```bash
mvn test
```

Tests run against an in-memory H2 database (`application-test.properties`, `test`
profile) — no MySQL instance needed for the test suite. Coverage focuses on
authentication, authorization/RBAC, reservation ownership, and sort-parameter
validation.
