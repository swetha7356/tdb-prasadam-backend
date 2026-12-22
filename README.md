# tdb-prasadam-backend

Prasadam (temple food offering) pre-order service for a temple board. Devotees pre-order items
such as Aravana or Appam and collect them at a temple counter on a chosen date.

## Stack
Java 21, Spring Boot 3.4, Spring Data JPA, Bean Validation, H2 (in-memory), Liquibase,
springdoc-openapi (Swagger UI), JUnit 5 + MockMvc, JaCoCo.

## Run the app
```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```
- API docs: http://localhost:8080/swagger-ui.html (JSON: `/v3/api-docs`)
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:prasadam`, user `sa`, no password)

## Run the tests
```bash
./mvnw verify
```
Runs all tests and fails if line or branch coverage drops below 70% (`jacoco.minimum.coverage`
in `pom.xml`). Coverage report: `target/site/jacoco/index.html`.

## Conventions
- Schema changes only through Liquibase (`src/main/resources/db/changelog/changes/`);
  Hibernate only validates the schema.
- Business dates use Indian Standard Time (`Asia/Kolkata`) from an injected `Clock`.

## Problems and pull requests
| # | Problem | PR |
|---|---------|----|
| P1 | Items and Orders API | _pending_ |
| P2 | Order Search | _pending_ |
| P3 | Daily Limits | _pending_ |
| P4 | Cancellation and Daily Collection | _pending_ |
