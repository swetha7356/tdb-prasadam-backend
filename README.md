# tdb-prasadam-backend

[![CI](https://github.com/swetha7356/tdb-prasadam-backend/actions/workflows/ci.yml/badge.svg)](https://github.com/swetha7356/tdb-prasadam-backend/actions/workflows/ci.yml)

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

GitHub Actions (`.github/workflows/ci.yml`) runs the same `./mvnw verify` on Java 21 for every push to `main`
and every pull request into `main`; test and coverage reports are kept as the `test-reports` build artifact.

## Try the API with Bruno
The `bruno/` folder is a [Bruno](https://www.usebruno.com/) collection (plain-text `.bru` files, versioned with the
code). Start the app, open the `bruno/` folder in Bruno ("Open Collection"), choose the `local` environment and
run the collection from the top. Each request saves the ids the next ones need, a collection script sets today's
IST date and a valid collection date, and every request has tests that replay the P1–P4 acceptance criteria:
the ₹250 total, the inactive item, phone search and page 2, the daily limit (4 + 2 rejected, 4 + 1 accepted),
cancellation freeing the limit, and the daily report total. Run it against a freshly started app, since the
in-memory database starts empty.

## Conventions
- Schema changes only through Liquibase (`src/main/resources/db/changelog/changes/`);
  Hibernate only validates the schema.
- Business dates use Indian Standard Time (`Asia/Kolkata`) from an injected `Clock`.

## P1 – Items and Orders API
Staff manage a temple's items with `POST /temples/{code}/items`, `PUT /items/{id}` (name, price, active flag),
`GET /temples/{code}/items` and `GET /items/{id}`. Devotees place an order with `POST /orders` (temple code, name,
phone, collection counter, collection date and item lines); the server prices each line from the database and
calculates the total, and `GET /orders/{id}` returns it. Orders for inactive items get 409 `ITEM_INACTIVE`. Every
error uses one JSON body: `{status, error, message, details[], path, timestamp}`.

```bash
curl -X POST localhost:8080/temples/SBM/items -H "Content-Type: application/json" -d '{"name":"Aravana","price":100}'
curl -X POST localhost:8080/orders -H "Content-Type: application/json" -d '{"templeCode":"SBM","devoteeName":"Ravi","phone":"9876543210","collectionCounter":"Pamba","collectionDate":"2027-01-10","lines":[{"itemId":1,"quantity":2}]}'
```

## P2 – Order Search
Counter staff search a temple's orders with
`GET /temples/{code}/orders?collectionDate=2027-01-10&status=PLACED&phone=9876543210&page=0&size=20`.
All filters are optional; phone is an exact match. Results come in pages (`size` up to 100) sorted by order id, so
pages never repeat or skip an order. Liquibase changeset `002` adds the indexes
`(temple_code, collection_date, status, id)` and `(temple_code, phone, id)`, and `OrderSearchIndexTest` checks with
`EXPLAIN` that both searches use them.

## P3 – Daily Limits
An item can have an optional `dailyLimit` (e.g. 500 tins of Aravana per collection date; omitted or `null` = no
limit). An order that would take an item over its limit for that collection date is rejected with 409
`DAILY_LIMIT_EXCEEDED`. Placing an order locks the ordered items' rows in the database (`SELECT ... FOR UPDATE`), adds up
the quantity already on placed orders, and checks the limit in the same transaction, so the limit holds for
simultaneous online and counter orders and across several app instances. `DailyLimitApiTest` fires 20 simultaneous
orders against a limit of 5 and checks exactly 5 succeed.

## P4 – Cancellation and Daily Collection
Staff cancel with `POST /orders/{id}/cancel` (allowed until the end of the collection date; cancelling twice returns
the cancelled order). A cancelled order no longer counts towards the item's daily limit, so the quantity can be ordered
again. Finance gets `GET /temples/{code}/reports/daily-collection?date=2026-12-22`: the total amount, the order
count and quantity and amount per item for orders **placed** on that date in IST (00:00 to 24:00 Asia/Kolkata),
excluding cancelled orders. Amounts are `NUMERIC`/`BigDecimal` sums of the prices saved on each order line, and the
total is the sum of the item amounts, so it matches to the paisa.

## Problems and pull requests
| # | Problem | PR |
|---|---------|----|
| P1 | Items and Orders API | [#2](https://github.com/swetha7356/tdb-prasadam-backend/pull/2) |
| P2 | Order Search | [#4](https://github.com/swetha7356/tdb-prasadam-backend/pull/4) |
| P3 | Daily Limits | [#6](https://github.com/swetha7356/tdb-prasadam-backend/pull/6) |
| P4 | Cancellation and Daily Collection | [#8](https://github.com/swetha7356/tdb-prasadam-backend/pull/8) |
