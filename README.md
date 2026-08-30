# Resource Booking System

A secure RESTful Resource Booking System built with **Spring Boot, Java 17, Spring Security, JWT, JPA/Hibernate, and MySQL**.

## Features
- JWT-based authentication
- BCrypt password encryption
- ADMIN and USER role-based access control
- Stateless Spring Security
- Resource CRUD operations
- Reservation management and ownership protection
- Reservation statuses: PENDING, CONFIRMED, CANCELLED
- Filtering by status and price
- Pagination and sorting
- Validation and global exception handling
- MySQL with JPA/Hibernate
- Swagger/OpenAPI documentation
- Seed ADMIN and USER accounts
- Spring Boot DevTools

## Technology Stack
- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- JWT (JJWT)
- MySQL
- Maven
- Swagger/OpenAPI
- Lombok
- Spring Boot DevTools

## Setup

### Requirements
- Java 17+
- Maven
- MySQL 8+

### Database Configuration
Update `src/main/resources/application.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

Database URL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/resource_booking_db
```

## Run the Application

```bash
mvn clean spring-boot:run
```

Application URL:

`http://localhost:8080`

# Seed Users

## ADMIN
- Email: `admin@example.com`
- Password: `Admin@123`
- Role: `ADMIN`

## USER
- Email: `user@example.com`
- Password: `User@123`
- Role: `USER`

# Swagger API Documentation

After starting the application, open:

`http://localhost:8080/swagger-ui/index.html`

Swagger allows you to view and test the available APIs.

## Testing Protected APIs
1. Call `POST /auth/login`.
2. Copy the JWT token.
3. Click **Authorize** in Swagger.
4. Enter:

```text
Bearer YOUR_JWT_TOKEN
```

5. Test the protected endpoints.

# API Endpoints

## Authentication

### Register User
**POST** `/auth/register`

```json
{
  "name": "Ehsan",
  "email": "ehsan@example.com",
  "password": "Password@123"
}
```

Newly registered users receive the `USER` role.

### Login
**POST** `/auth/login`

```json
{
  "email": "admin@example.com",
  "password": "Admin@123"
}
```

Use the returned JWT token:

```text
Authorization: Bearer JWT_TOKEN
```

# Resource APIs

| Method | Endpoint | Access |
|---|---|---|
| GET | `/resources` | ADMIN, USER |
| GET | `/resources/{id}` | ADMIN, USER |
| POST | `/resources` | ADMIN |
| PUT | `/resources/{id}` | ADMIN |
| DELETE | `/resources/{id}` | ADMIN |

### Create Resource Example

```json
{
  "name": "Conference Room A",
  "type": "ROOM",
  "description": "Large meeting room",
  "available": true
}
```

### Pagination and Sorting

`GET /resources?page=0&size=10&sort=name`

# Reservation APIs

| Method | Endpoint | Access |
|---|---|---|
| POST | `/reservations` | ADMIN, USER |
| GET | `/reservations` | ADMIN, USER |
| GET | `/reservations/{id}` | ADMIN, Owner USER |
| PUT | `/reservations/{id}` | ADMIN |
| DELETE | `/reservations/{id}` | ADMIN, Owner USER |

### Create Reservation

**POST** `/reservations`

```json
{
  "resourceId": 1,
  "startTime": "2026-09-20T10:00:00",
  "endTime": "2026-09-20T12:00:00",
  "price": 500.00,
  "status": "PENDING"
}
```

The logged-in user is automatically identified from the JWT. Do not send `userId`.

## Filtering

- By status: `/reservations?status=PENDING`
- Minimum price: `/reservations?minPrice=100`
- Maximum price: `/reservations?maxPrice=1000`
- Combined:

`/reservations?status=PENDING&minPrice=100&maxPrice=1000&page=0&size=5&sort=price`

# Roles

## ADMIN Responsibilities
ADMIN manages the complete system:
- Create, update, and delete resources
- View all resources
- View all reservations
- Update reservation details and statuses
- Delete any reservation

## USER Responsibilities
USER is a normal customer:
- View resources
- Create reservations
- View only their own reservations
- Access only their own reservation details
- Delete only their own reservations

USER cannot manage resources or view other users' reservations.

# Security
- JWT authentication
- Stateless sessions
- BCrypt password hashing
- Role-based authorization
- Protected endpoints
- Reservation ownership validation
- User identity taken from JWT

# Testing Flow
1. Start MySQL.
2. Configure the database password.
3. Run the application.
4. Login as ADMIN.
5. Create a resource.
6. Login as USER.
7. Create a reservation.
8. Check USER reservations.
9. Login as ADMIN.
10. View all reservations.

# Assignment Requirements Covered
- JWT login authentication
- ADMIN and USER RBAC
- Resource CRUD
- Reservation management
- Reservation ownership
- Reservation statuses
- Decimal price
- Filtering
- Pagination
- Sorting
- Validation
- Error handling
- MySQL integration
- JPA/Hibernate
- Swagger/OpenAPI
- Seed users
- Clean layered architecture
- Spring Boot DevTools
