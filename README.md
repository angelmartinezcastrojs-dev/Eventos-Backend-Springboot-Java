# Events Backend — Spring Boot

REST API for managing events, built with Java and Spring Boot. It exposes public event browsing, JWT-based authentication, and role-protected event creation, updates, and deletion.

## Features

- Full event CRUD with DTOs and MapStruct mapping between entities and responses.
- User registration and login with BCrypt-hashed passwords.
- Stateless JWT authentication (JJWT) with a custom authentication filter and entry point.
- Role-based authorization: event reads are public; writes require the `ADMIN` role.
- Bean Validation on auth and event payloads, with centralized error responses.
- Paginated event listing (`Pageable`) and lookup by name.
- Seed data loaded at startup (roles, users, and sample events) for local development.
- H2 console enabled for local inspection.

## Tech Stack

| Area | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 3.5.6 (Spring Web, Spring Data JPA, Spring Security, Bean Validation) |
| Security | JWT via JJWT 0.12.6, BCrypt |
| Mapping | MapStruct 1.6.3 |
| Database | H2 (runtime, local development); PostgreSQL driver included |
| Build | Maven (wrapper included) |
| Utilities | Lombok |

## Architecture

```text
src/main/java/com/gestion/eventos/api/
├── controller/    # AuthController and EventController (REST endpoints)
├── service/       # Auth and event service interfaces + implementations
├── repository/    # Spring Data JPA repositories (users, roles, events)
├── domain/        # JPA entities: User, Role, Event
├── dto/           # Login, JWT response, and event request/response DTOs
├── mapper/        # MapStruct event mapper
├── security/      # Security config, JWT filter, token provider, entry point
├── exception/     # Global exception handler and error details
└── data/          # Startup seed data (DataLoader)
```

## Getting Started

### Prerequisites

- JDK 21 or newer

### Configuration

JWT settings live in `src/main/resources/application.properties` (`jwt.secret`, `jwt.expiration`). Before running anywhere beyond local development, provide your own secret through the environment instead of relying on the committed value:

```bash
export JWT_SECRET="<long-random-secret>"
export JWT_EXPIRATION="<expiration-in-milliseconds>"
```

No datasource is configured in `application.properties`, so the app starts with the embedded H2 database (Hibernate `ddl-auto=update`, SQL logging enabled). The PostgreSQL driver is on the classpath; to use PostgreSQL, supply the standard Spring datasource variables:

```bash
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/<database>"
export SPRING_DATASOURCE_USERNAME="<database-user>"
export SPRING_DATASOURCE_PASSWORD="<database-password>"
```

### Run Locally

```bash
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`. The API listens on Spring Boot's default port, `8080`. There is no Dockerfile or Compose file in this repository.

> Note: `DataLoader` seeds development users and events on startup. Review and remove or secure that seed data before deploying.

## API Endpoints

### Authentication

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/register` | Public | Register a user (`201 Created`) |
| `POST` | `/api/v1/auth/login` | Public | Log in and receive a JWT |

### Events

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/v1/events` | Public | List events (paginated) |
| `GET` | `/api/v1/events/{id}` | Public | Get an event by ID |
| `GET` | `/api/v1/events/name/{name}` | Public | Get an event by name |
| `POST` | `/api/v1/events` | `ADMIN` | Create an event (`201 Created`) |
| `PUT` | `/api/v1/events/{id}` | `ADMIN` | Update an event |
| `DELETE` | `/api/v1/events/{id}` | `ADMIN` | Delete an event (`204 No Content`) |

### Example Requests

Register and log in:

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username": "eventfan", "password": "<password>"}'

curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "eventfan", "password": "<password>"}'
```

Login returns a JWT payload shaped like:

```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer"
}
```

Create an event (requires an `ADMIN` token):

```bash
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt>" \
  -d '{
    "name": "Spring Boot Workshop",
    "description": "Hands-on session on building REST APIs.",
    "date": "2027-03-15T18:00:00",
    "location": "Mexico City",
    "capacity": 100
  }'
```

Event responses include `id`, `name`, `description`, `date`, `location`, `capacity`, and `createdAt`. Validation requires a name (3–100 characters), a description (up to 500 characters), a present-or-future date, a location, and a capacity of at least 1. Invalid payloads return `400 Bad Request`; missing events return `404 Not Found` with a structured error body.

## Authentication and Roles

Authentication is stateless: clients send the JWT as `Authorization: Bearer <token>`, and a filter validates it on each request. CSRF is disabled and sessions are not used. Roles are persisted in the database and seeded at startup (`ADMIN`, `USER`); only `ADMIN` can create, update, or delete events, while reads and the auth endpoints are public. The H2 console path is also permitted for local development.

## Database

Entities (`User`, `Role`, `Event`) are persisted through Spring Data JPA repositories. Users have a many-to-many relationship with roles. With the default configuration the schema is created in embedded H2 on startup and seeded by `DataLoader`.

## Testing

```bash
./mvnw test
```

The current test suite contains a single Spring Boot context-load test (`ApiApplicationTests`). Controllers, services, and security rules do not have dedicated tests yet, and no coverage is measured.

## Project Status

The core API — auth, JWT security, and event CRUD — is implemented. Remaining hardening for production use includes externalizing the JWT secret, removing development seed credentials and the public H2 console, and adding automated tests beyond the context-load check.

## Author

**Angel Josué Martínez Castro**

- GitHub: [angelmartinezcastrojs-dev](https://github.com/angelmartinezcastrojs-dev)
- LinkedIn: [Angel Josué Martínez Castro](https://www.linkedin.com/in/angel-josu%C3%A9-mart%C3%ADnez-castro-3804121a9/)
