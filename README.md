# Student Management REST API

A layered Spring Boot REST API for creating, reading, updating, and deleting student records stored in PostgreSQL. The service is configured for Java 17, container deployment, database-backed health checks, and environment-based configuration.

## Technology stack

- Java 17 and Spring Boot (the version already configured by the Initializr project)
- Maven
- Spring Web MVC, Spring Data JPA, Hibernate, Jakarta Bean Validation
- PostgreSQL 16 and the PostgreSQL JDBC driver
- Spring Boot Actuator
- JUnit 5, Mockito, and Spring Boot test support
- Docker with a multi-stage build

## Architecture

The application follows a conventional layered design:

- `controller` maps HTTP requests and response codes.
- `service` owns transactional business behavior and DTO/entity mapping.
- `repository` contains Spring Data access methods.
- `entity` maps the student table through JPA.
- `dto` contains validated API requests and API responses.
- `exception` defines domain errors and a consistent REST error response.
- `config` contributes safe application metadata to Actuator.

Controllers do not access the database directly. The service uses the repository for all persistence operations. Email addresses are trimmed and normalized to lowercase before storage, checked case-insensitively, and protected by a database unique constraint.

## Project structure

```text
src/
├── main/
│   ├── java/com/eei6369/studentmanagement/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── service/
│   │   └── StudentManagementApplication.java
│   └── resources/application.properties
└── test/java/com/eei6369/studentmanagement/
    ├── controller/
    ├── dto/
    ├── exception/
    └── service/
Dockerfile
.dockerignore
pom.xml
```

## Prerequisites

- Java 17 or newer (the project compiles to Java 17 bytecode)
- Maven 3.9 or newer; `mvnw.cmd` is included for Windows
- PostgreSQL 16, or a PostgreSQL-compatible AWS RDS instance
- Docker Desktop or another Docker Engine for image builds

## PostgreSQL and environment variables

Create a database named `eei6369db` and a database user with permission to connect and create/update tables. The app does not include an embedded database. Configure the connection through these variables:

| Variable | Default | Description |
| --- | --- | --- |
| `DB_HOST` | `localhost` | PostgreSQL host name |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `eei6369db` | Database name |
| `DB_USERNAME` | empty | Database user; set before starting |
| `DB_PASSWORD` | empty | Database password; set outside source control |
| `DB_SSLMODE` | `require` | PostgreSQL JDBC SSL mode; use `disable` only for a local server without TLS |
| `DB_POOL_MAX_SIZE` | `10` | Hikari maximum connection pool size |
| `DB_POOL_MIN_IDLE` | `2` | Hikari minimum idle connections |
| `DDL_AUTO` | `update` | Hibernate schema action for this practical |
| `PORT` | `8080` | HTTP listening port |

For local development, set credentials in the current PowerShell session. These values are not written into the project:

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "5432"
$env:DB_NAME = "eei6369db"
$env:DB_USERNAME = "student_api"
$env:DB_PASSWORD = Read-Host "PostgreSQL password"
$env:DB_SSLMODE = "disable" # Use only when local PostgreSQL has TLS disabled.
```

For a deployed database, leave `DB_SSLMODE` at `require` to encrypt traffic. For certificate and host verification, set `DB_SSLMODE=verify-full` and configure the PostgreSQL driver's `sslrootcert` connection property to the trusted RDS CA bundle path. For example, in PowerShell:

```powershell
$env:SPRING_DATASOURCE_HIKARI_DATA_SOURCE_PROPERTIES_SSLROOTCERT = "C:\certs\global-bundle.pem"
```

Mount the certificate read-only into a container if the application runs in Docker. Never disable TLS for a public or production database connection.

## Local setup and run

Start PostgreSQL 16 and create the database/user, then set the environment variables above. From PowerShell:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd package
.\mvnw.cmd spring-boot:run
```

If the wrapper is unavailable in your environment, use an installed Maven command instead:

```powershell
mvn clean test
mvn package
mvn spring-boot:run
```

The API listens on `http://localhost:8080` by default. For deployments, use `DDL_AUTO=validate` once the schema is managed by a migration process. Hibernate `update` is convenient for this practical but should not replace controlled database migrations for production schema changes.

## Build and run with Docker

Build the multi-stage image from the project root:

```powershell
docker build -t student-management:latest .
```

Run it while passing database settings through the environment. Avoid putting credentials in the image or source files:

```powershell
docker run --rm -p 8080:8080 `
  -e DB_HOST="your-rds-endpoint" `
  -e DB_PORT="5432" `
  -e DB_NAME="eei6369db" `
  -e DB_USERNAME="student_api" `
  -e DB_PASSWORD="$env:DB_PASSWORD" `
  -e DB_SSLMODE="require" `
  student-management:latest
```

The runtime image contains only the executable JAR, runs as an unprivileged user, exposes port 8080, and sets a container-aware JVM memory limit.

## REST API

All endpoints use JSON. Required fields are `firstName`, `lastName`, `email`, and `course`. `phoneNumber` is optional. `enrollmentDate` is an optional ISO date (`YYYY-MM-DD`); it defaults to the current date on creation and is kept unchanged on update when omitted.

| Method | Path | Success response |
| --- | --- | --- |
| `POST` | `/api/students` | `201 Created`, student body, and `Location` header |
| `GET` | `/api/students` | `200 OK`, array of students |
| `GET` | `/api/students/{id}` | `200 OK`, student body |
| `PUT` | `/api/students/{id}` | `200 OK`, updated student body |
| `DELETE` | `/api/students/{id}` | `204 No Content` |

Example create request:

```json
{
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane.doe@example.com",
  "phoneNumber": "+1-555-0100",
  "course": "Computer Science",
  "enrollmentDate": "2026-09-01"
}
```

Example student response:

```json
{
  "id": 1,
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane.doe@example.com",
  "phoneNumber": "+1-555-0100",
  "course": "Computer Science",
  "enrollmentDate": "2026-09-01",
  "createdAt": "2026-09-01T12:00:00Z",
  "updatedAt": "2026-09-01T12:00:00Z"
}
```

Errors use a consistent shape. A duplicate email returns `409 Conflict`, a missing student returns `404 Not Found`, and invalid request data returns `400 Bad Request`.

```json
{
  "timestamp": "2026-09-01T12:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "A student with this email already exists.",
  "path": "/api/students"
}
```

## Health and application info

Actuator exposes only health and info:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
Invoke-RestMethod http://localhost:8080/actuator/info
```

The health endpoint includes Spring Boot's database health contributor, which executes a database check. Its overall status becomes `DOWN` when PostgreSQL cannot be reached. Health details are hidden, and environment variables are not exposed.

## AWS RDS PostgreSQL

1. Create a PostgreSQL 16 RDS instance and database, then create a least-privilege application user.
2. Configure the RDS security group to allow TCP 5432 only from the application EC2 security group. Keep public access disabled unless a reviewed network design requires otherwise.
3. On EC2, provide `DB_HOST` as the RDS endpoint, `DB_PORT=5432`, `DB_NAME`, `DB_USERNAME`, and `DB_PASSWORD` through a protected service environment or secret manager integration.
4. Keep `DB_SSLMODE=require` for encrypted transport. For server identity checks, use `DB_SSLMODE=verify-full` and configure the current AWS RDS CA bundle through `SPRING_DATASOURCE_HIKARI_DATA_SOURCE_PROPERTIES_SSLROOTCERT` to the mounted bundle path.
5. Set `DDL_AUTO=validate` after schema creation is managed separately, then deploy the image and check `/actuator/health` from an allowed network.

Do not put the RDS endpoint, credentials, or certificate bundle contents in source control. This repository contains no AWS endpoint or credentials.

## Security notes

- Credentials come from environment-based configuration and are not committed.
- PostgreSQL SSL mode is configurable and defaults to encrypted connections (`require`).
- Input DTOs are validated before service operations; the database also enforces email uniqueness.
- API errors do not return exception stack traces or database messages.
- Actuator exposes health and application name only, with health details disabled.
- The Docker runtime uses a non-root account and copies only the built application JAR.
- No authentication or authorization layer is included, as none was required for this assignment. Put the API behind suitable network controls before exposing it publicly.
