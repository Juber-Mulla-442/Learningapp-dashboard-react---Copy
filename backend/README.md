# Learning Application Backend Documentation

## Overview
This is the backend for the Learning Application, built using Java Spring Boot. The backend provides RESTful APIs for managing users, courses, lessons, and tracking progress.

## Project Structure
```
backend
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── learningapp
│   │   │           ├── config
│   │   │           ├── controller
│   │   │           ├── dto
│   │   │           ├── exception
│   │   │           ├── model
│   │   │           ├── repository
│   │   │           ├── security
│   │   │           └── service
│   │   │               └── validation
│   │   └── resources
│   │       └── db
│   │           └── migration
│   └── test
├── pom.xml
└── .env.example
```

### Where the code lives

* `service/validation/ValidationUtils.java` — the checks that several services share: trimming a
  value, rejecting a missing one, rejecting two passwords that do not match.
* `service/validation/RequestValidator.java` — the checks a request has to pass before the
  services act on it: the course, the lesson and the user have to exist, the Qaida display order
  has to be free, a published lesson has to carry content.
* `service/BaseService.java` — how a service reports a record that does not exist.
* `controller/BaseController.java` — how a controller answers: `200 OK`, `201 Created` and
  `204 No Content`.
* `exception/GlobalExceptionHandler.java` — how every failure becomes a response.

## Database schema and migrations

The `db/migration` directory holds reference schema files. Neither `V1__init.sql` nor
`V2__progress_integrity.sql` runs automatically: the backend has no Flyway or Liquibase on
the classpath, so `spring.jpa.hibernate.ddl-auto: update` owns the live schema.

* `V1__init.sql` documents the schema Hibernate generates. The `progress` table is keyed by
  `user_id` and `lesson_id` and has no redundant `course_id` column; the `lesson` table has a
  `course_id` foreign key to `courses`.
* `V2__progress_integrity.sql` holds optional database level constraints for the progress
  table. It is NOT applied automatically. Apply it by hand, against a backup, if you want the
  database itself to reject orphaned progress rows.

Both files are inert reference material. See Phase 7 of the fix plan if a versioned migration
tool is introduced later.

## Technologies Used
- Java 11+
- Spring Boot
- Maven
- JPA/Hibernate
- MySQL (or any other database of your choice)
- springdoc-openapi (generated API documentation)

## Getting Started
1. Clone the repository:
   ```
   git clone <repository-url>
   ```
2. Navigate to the backend directory:
   ```
   cd backend
   ```
3. Install dependencies:
   ```
   mvn install
   ```
4. Configure your database settings in `src/main/resources/application.yml`.
5. Run the application:
   ```
   mvn spring-boot:run
   ```

## API Endpoints
- **Authentication**
  - POST `/api/auth/login`
  - POST `/api/auth/register`

- **Courses**
  - GET `/api/courses`
  - POST `/api/courses`
  - GET `/api/courses/{id}`
  - PUT `/api/courses/{id}`
  - DELETE `/api/courses/{id}`

- **Lessons**
  - GET `/api/lessons`
  - GET `/api/lessons/by-course/{courseId}`
  - POST `/api/lessons`
  - GET `/api/lessons/{id}`
  - PUT `/api/lessons/{id}`
  - DELETE `/api/lessons/{id}`

- **Progress**
  - GET `/api/progress`
  - POST `/api/progress`
  - GET `/api/progress/{userId}`
  - GET `/api/progress/{userId}/course/{courseId}`
  - PUT `/api/progress/{id}`
  - DELETE `/api/progress/{id}`

- **Users**
  - GET `/api/users`
  - GET `/api/users/{id}`

## API documentation

The API contract is generated from the controllers with springdoc-openapi.

| Path | What it serves |
|---|---|
| `/v3/api-docs` | The OpenAPI 3 contract, as JSON |
| `/swagger-ui.html` | The browsable documentation UI |

Both paths require the ADMIN role, the same as the rest of the administration endpoints. Send
the token from `POST /api/auth/login` in the `Authorization` header:

```
curl -H "Authorization: Bearer <token>" http://localhost:8080/v3/api-docs
```

The title, the description and the version in the generated documentation come from
`API_DOCS_TITLE`, `API_DOCS_DESCRIPTION` and `API_DOCS_VERSION`, which default to
`Learning App API`, a one line description and `1.0.0`.

## Data model

```
users  1 ────< progress >──── 1 lesson >──── 1 courses
```

* A **course** owns its **lessons**. A lesson always belongs to exactly one course; the
  `course_id` column is `NOT NULL`.
* **Progress** records how far a user has got through a single lesson. It is keyed by
  `user_id` and `lesson_id`, with a unique constraint on that pair.
* Progress has no `course_id` column. The course a progress row belongs to is derived from the
  lesson it points at, so the course id is never stored twice and cannot disagree with itself.
* `user_id` and `lesson_id` are plain identifiers rather than foreign keys, so referential
  integrity is enforced in the service layer: deleting a user, a lesson or a course removes the
  progress rows that point at it. `db/migration/V2__progress_integrity.sql` can add the
  equivalent database level constraints.

### Course lessons and progress

`GET /api/courses/{id}` returns the course with its lesson identifiers, as it always has. Add
`?include=lessons` to also receive the full lesson objects, and use
`GET /api/lessons/by-course/{courseId}` to list the lessons of a course.
`GET /api/progress/{userId}/course/{courseId}` returns the progress a user has made across a
single course.

## Testing
To run the tests, use the following command:
```
mvn test
```

The suite covers the whole backend: the API contract, the authentication flow, the data
integrity rules, the validation, the edge cases and the security rules. It runs against an
in-memory H2 database, so it needs no database server and it never touches the development
PostgreSQL database.

### Coverage report

JaCoCo writes a coverage report during `verify`:

```
mvn verify
```

The report is at `target/site/jacoco/index.html`. Open it in a browser to see which classes
are covered and which are not. The current figures are 94.8% of the lines and 81.2% of the
branches.

### Performance benchmarks

The `backend-perf` module holds the JMH benchmarks. From the repository root:

```
mvn -pl backend-perf -am package
java -jar backend-perf/target/benchmarks.jar
```

List what is available without running anything:

```
java -jar backend-perf/target/benchmarks.jar -l
```

Run a single benchmark:

```
java -jar backend-perf/target/benchmarks.jar JwtTokenBenchmark.generateToken
```

The benchmarks build their own in-memory H2 database, so they never connect to the
PostgreSQL `juber` database.

### Frontend tests

The frontend has its own Jest suite, in the `frontend` directory:

```
npm test
npm run test:watch
npm run test:coverage
```

## Environment Variables
Refer to `.env.example` for the required environment variables.

Copy `.env.example` to `.env` in this directory and fill in the values. The application reads
`.env` automatically, so no extra flags are needed. `.env` is ignored by git.

| Variable | Purpose | Default |
|---|---|---|
| `DB_URL` | JDBC connection URL | `jdbc:postgresql://localhost:5432/juber` |
| `DB_USERNAME` | Database user | `postgres` |
| `DB_PASSWORD` | Database password | empty |
| `DB_DRIVER` | JDBC driver class | `org.postgresql.Driver` |
| `JWT_SECRET` | HMAC signing secret for tokens | generated per run (WARN logged) |
| `JWT_EXPIRATION` | Token lifetime in milliseconds | `86400000` (24 hours) |
| `ADMIN_USERNAME` / `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Optional bootstrap admin | unset |
| `ADMIN_PASSWORD_MIN_LENGTH` | Minimum bootstrap password length | `0` (any) |
| `CORS_ALLOWED_ORIGIN_PATTERNS` | Comma separated origin patterns | localhost, 10.\*, 192.168.\*, 172.16-31.\* |
| `MAIL_HOST` and friends | SMTP server for password reset emails | unset (reset link is logged instead) |
| `PASSWORD_RESET_BASE_URL` | Base URL used to build the emailed reset link | `http://localhost:3000` |
| `PASSWORD_RESET_TOKEN_TTL_MINUTES` | Reset token lifetime in minutes | `30` |
| `PASSWORD_RESET_DEV_MODE` | Log the reset link instead of emailing it | `false` |
| `API_DOCS_TITLE` | Title shown in the generated API documentation | `Learning App API` |
| `API_DOCS_DESCRIPTION` | Description shown in the generated API documentation | one line about the API |
| `API_DOCS_VERSION` | Version shown in the generated API documentation | `1.0.0` |

> **JWT secret:** always set `JWT_SECRET` in production. When it is missing the application
> generates a random secret at startup and logs a warning; all tokens then become invalid after
> a restart.

## Password Reset

Two public endpoints implement account recovery:

- `POST /api/auth/forgot-password` with `{"email": "..."}` — always responds with a success
  message so the endpoint cannot be used to discover which email addresses are registered.
- `POST /api/auth/reset-password` with `{"token": "...", "password": "...", "confirmPassword": "..."}`
  — sets the new password.

Reset tokens are single use, expire after the configured TTL, and are stored only as a SHA-256
hash. The frontend pages are at `/forgot-password` and `/reset-password`.

## License
This project is licensed under the MIT License - see the LICENSE file for details.