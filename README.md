<<<<<<< HEAD
# Resource Booking System

Spring Boot 3 + Java 17 REST API implementing JWT authentication, RBAC, resource CRUD, reservations, filtering, pagination, sorting, validation, MySQL, Swagger/OpenAPI, seed users, and DevTools.

## Requirements
- Java 17+
- Maven 3.9+
- MySQL 8+

## MySQL configuration
Update `src/main/resources/application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

The database `resource_booking_db` is created automatically when MySQL permissions allow it.

## Run
```bash
mvn clean spring-boot:run
```

## Seed users
- ADMIN: `admin@example.com` / `Admin@123`
- USER: `user@example.com` / `User@123`

## Login
`POST /auth/login`
```json
{"email":"admin@example.com","password":"Admin@123"}
```

Use the returned token:
`Authorization: Bearer <TOKEN>`

## Main endpoints
### Public
- POST `/auth/register`
- POST `/auth/login`

### Resources
- GET `/resources?page=0&size=10&sort=name` — ADMIN/USER
- GET `/resources/{id}` — ADMIN/USER
- POST `/resources` — ADMIN
- PUT `/resources/{id}` — ADMIN
- DELETE `/resources/{id}` — ADMIN

### Reservations
- POST `/reservations` — ADMIN/USER; authenticated user is taken from JWT
- GET `/reservations?status=PENDING&minPrice=10&maxPrice=100&page=0&size=10&sort=price`
  - ADMIN sees all reservations
  - USER sees only own reservations
- GET `/reservations/{id}` — ownership enforced for USER
- PUT `/reservations/{id}` — ADMIN
- DELETE `/reservations/{id}` — ADMIN/USER with ownership enforcement

## Swagger
After starting the app:
- `/swagger-ui/index.html`

## Important assignment coverage
- BCrypt password hashing
- JWT stateless authentication
- ADMIN and USER RBAC
- Protected endpoints
- Resource CRUD
- Reservation ownership
- PENDING / CONFIRMED / CANCELLED statuses
- Decimal reservation price
- Filtering by status/min/max price
- Pagination and optional sorting
- MySQL with JPA/Hibernate
- Validation and global error handling
- OpenAPI/Swagger
- Seed ADMIN and USER accounts
- Basic test structure
- Spring Boot DevTools dependency
=======
# backend-developer-as-final-73301-ehsanahmad
Final Project Assignment - This repository contains the complete final project code and documentation.
>>>>>>> 615834f21eb857923bd06fa56e9f2f0b5894548d
