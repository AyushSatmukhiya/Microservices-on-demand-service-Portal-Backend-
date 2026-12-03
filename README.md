# WorkOnCall — On-Demand Service Platform (Microservices)

WorkOnCall is a distributed backend application built using **Java 21**, **Spring Boot**, and **Spring Cloud**. It connects customers with local service providers through a decoupled microservices architecture featuring centralized routing, service discovery, inter-service communication, database-per-service isolation, UUID token-based authentication with gateway-level role-based authorization, and standardized error handling.

## Architecture & Microservices

| Service | Port | Description |
| :--- | :--- | :--- |
| **Eureka Server** | `8761` | Service registry for dynamic discovery across all microservices. |
| **API Gateway** | `8080` | Single entry point routing external requests via load-balanced `lb://` paths and enforcing token authentication & role-based access control. |
| **Auth & User Service** | `8081` | Handles user and provider registration, login, BCrypt password encoding, UUID token generation, and token validation. |
| **Service Catalog Service** | `8082` | Manages service categories and provider listings. |
| **Booking Service** | `8083` | Controls end-to-end booking lifecycles (`REQUESTED` → `ACCEPTED` → `IN_PROGRESS` → `COMPLETED`). |
| **Payment & Review Service** | `8084` | Processes payments for completed bookings, generates transaction IDs, and manages provider reviews. |

## Tech Stack

- **Language & Framework:** Java 21, Spring Boot 3.x
- **Microservices & Cloud:** Spring Cloud Netflix Eureka, Spring Cloud Gateway MVC, OpenFeign
- **Security:** Spring Security (`BCryptPasswordEncoder`), Custom UUID Token Authentication & Gateway RBAC Filter
- **Database & ORM:** PostgreSQL, Spring Data JPA / Hibernate
- **Validation & Error Handling:** Jakarta Bean Validation (`@Valid`), Centralized `@RestControllerAdvice`
- **Testing:** Postman

## Authentication & Role-Based Authorization (Gateway + Auth Service)

WorkOnCall secures API access without JWT complexity using a stateful **UUID Token Authentication & Role-Based Access Control (RBAC)** flow across `auth-user-service` and `api-gateway`:

- **UUID Token Generation (`POST /api/auth/login`):** `auth-user-service` verifies credentials with `BCryptPasswordEncoder`, generates a unique `UUID` token, saves it to the `auth_token` column in `workoncall_auth_db`, and returns it in the login response (while hiding the password field via Jackson annotations).
- **Token Validation Endpoint (`GET /api/auth/validate`):** Internal endpoint in `auth-user-service` that validates bearer tokens and returns the authenticated user's `id`, `email`, and `role` (`CUSTOMER` or `PROVIDER`).
- **Gateway Security Filter (`AuthenticationFilter`):** A `OncePerRequestFilter` in `api-gateway` uses an **OpenFeign** client (`AuthClient`) to intercept incoming requests before routing:
  - **Public Routes:** `/api/auth/register` and `/api/auth/login` bypass token checks.
  - **`401 Unauthorized`:** Blocks requests with missing, malformed, or invalid `Authorization: Bearer <token>` headers.
  - **`403 Forbidden`:** Enforces role-based permissions—restricting booking creation, payments, and reviews to `CUSTOMER` users, and restricting service listing creation and booking status updates to `PROVIDER` users.

## Validation & Global Exception Handling

Every microservice implements a dedicated **`@RestControllerAdvice` Global Exception Handler** paired with **Jakarta Bean Validation (`@Valid`)** on request DTOs and entities to ensure predictable, structured JSON error responses instead of raw stack traces:

- **`400 Bad Request` (`MethodArgumentNotValidException` / `HttpMessageNotReadableException`):** Captures field-level validation errors (e.g., blank review comments, invalid ratings, missing fields) and malformed JSON or invalid enum payloads (`Role`, `BookingStatus`), returning a clean field-to-message error map.
- **`401 Unauthorized` / `403 Forbidden`:** Returned cleanly by the API Gateway filter when a token is missing/invalid or when a user lacks the required role for an operation.
- **`404 Not Found`:** Handled cleanly when requested users, service listings, bookings, or payments do not exist.
- **`409 Conflict` / Business Rule Violations:** Prevents duplicate payments, reviews on uncompleted bookings, or invalid booking status transitions.
- **`502 / 503` Inter-Service Feign Errors (`FeignException`):** Gracefully catches downstream service failures during OpenFeign calls and translates them into clear API responses.

## Key Features

- **Centralized API Routing & Security:** All client traffic enters through the API Gateway (`8080`), which authenticates bearer tokens, enforces role permissions, and resolves service instances dynamically via Eureka.
- **Inter-Service Communication:** Uses **OpenFeign** clients for gateway-to-auth token validation as well as booking state verification and aggregated booking summaries across services.
- **Database-per-Service:** Each microservice maintains its own isolated PostgreSQL database (`workoncall_auth_db`, `workoncall_catalog_db`, `workoncall_booking_db`, `workoncall_payment_db`) to prevent tight coupling.

## Startup Order

1. Start **PostgreSQL** and ensure individual service databases are created.
2. Start **Eureka Server** (`8761`).
3. Start core microservices (**Auth-User**, **Service-Catalog**, **Booking**, **Payment-Review**).
4. Start **API Gateway** (`8080`).
5. Login via `POST http://localhost:8080/api/auth/login` to obtain a token, then pass `Authorization: Bearer <token>` in Postman for protected endpoints.