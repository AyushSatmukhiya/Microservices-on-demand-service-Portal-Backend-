\# WorkOnCall — On-Demand Service Platform (Microservices)



WorkOnCall is a distributed backend application built using \*\*Java 21\*\*, \*\*Spring Boot\*\*, and \*\*Spring Cloud\*\*. It connects customers with local service providers through a decoupled microservices architecture featuring centralized routing, service discovery, inter-service communication, database-per-service isolation, and standardized error handling.



\## Architecture \& Microservices



| Service | Port | Description |

| :--- | :--- | :--- |

| \*\*Eureka Server\*\* | `8761` | Service registry for dynamic discovery across all microservices. |

| \*\*API Gateway\*\* | `8080` | Single entry point routing external requests via load-balanced `lb://` paths. |

| \*\*Auth \& User Service\*\* | `8081` | Handles user and provider registration, login, password encoding, and role management. |

| \*\*Service Catalog Service\*\* | `8082` | Manages service categories and provider listings. |

| \*\*Booking Service\*\* | `8083` | Controls end-to-end booking lifecycles (`REQUESTED` → `ACCEPTED` → `IN\_PROGRESS` → `COMPLETED`). |

| \*\*Payment \& Review Service\*\* | `8084` | Processes payments for completed bookings, generates transaction IDs, and manages provider reviews. |



\## Tech Stack



\* \*\*Language \& Framework:\*\* Java 21, Spring Boot 3.x

\* \*\*Microservices \& Cloud:\*\* Spring Cloud Netflix Eureka, Spring Cloud Gateway MVC, OpenFeign

\* \*\*Security:\*\* Spring Security (BCrypt password encoding)

\* \*\*Database \& ORM:\*\* PostgreSQL, Spring Data JPA / Hibernate

\* \*\*Validation \& Error Handling:\*\* Jakarta Bean Validation (`@Valid`), Centralized `@RestControllerAdvice`

\* \*\*Testing:\*\* Postman



\## Validation \& Global Exception Handling



Every microservice implements a dedicated \*\*`@RestControllerAdvice` Global Exception Handler\*\* paired with \*\*Jakarta Bean Validation (`@Valid`)\*\* on request DTOs and entities to ensure predictable, structured JSON error responses instead of raw stack traces:



\* \*\*`400 Bad Request` (`MethodArgumentNotValidException` / `HttpMessageNotReadableException`):\*\* Captures field-level validation errors (e.g., blank review comments, invalid ratings, missing fields) and malformed JSON or invalid enum payloads (`Role`, `BookingStatus`), returning a clean field-to-message error map.

\* \*\*`404 Not Found`:\*\* Handled cleanly when requested users, service listings, bookings, or payments do not exist.

\* \*\*`409 Conflict` / Business Rule Violations:\*\* Prevents duplicate payments, reviews on uncompleted bookings, or invalid booking status transitions.

\* \*\*`502 / 503` Inter-Service Feign Errors (`FeignException`):\*\* Gracefully catches downstream service failures during OpenFeign calls and translates them into clear API responses.



\## Key Features



\* \*\*Centralized API Routing:\*\* All client traffic enters through the API Gateway (`8080`), resolving service instances dynamically via Eureka.

\* \*\*Inter-Service Communication:\*\* Uses \*\*OpenFeign\*\* clients to validate booking states and fetch aggregated booking summaries across services.

\* \*\*Database-per-Service:\*\* Each microservice maintains its own isolated PostgreSQL database (`workoncall\_auth\_db`, `workoncall\_catalog\_db`, `workoncall\_booking\_db`, `workoncall\_payment\_db`) to prevent tight coupling.



\## Startup Order



1\. Start \*\*PostgreSQL\*\* and ensure individual service databases are created.

2\. Start \*\*Eureka Server\*\* (`8761`).

3\. Start core microservices (\*\*Auth-User\*\*, \*\*Service-Catalog\*\*, \*\*Booking\*\*, \*\*Payment-Review\*\*).

4\. Start \*\*API Gateway\*\* (`8080`).

5\. Test endpoints and validation error responses via Postman through `http://localhost:8080`.

