# Brillio Listings API

Spring Boot REST API for searching, creating, and retrieving property listings.
It uses SQLite for local persistence and exposes ranked, paginated search results
plus operations for a listing identified by the composite key `source` and `id`.

## Technologies

- Java 21 with Spring Boot.
- Spring Web MVC for REST endpoints.
- Spring JDBC for database access.
- SQLite for local persistence.
- JUnit and Spring test support for unit and integration tests.
- JaCoCo for test coverage reports.
- Checkstyle and PMD for code quality checks.

## High-level architecture

```mermaid
flowchart LR
        Frontend[React frontend] --> Controller[Spring REST controller]
        Controller --> Services[Application services]
        Services --> Repository[Listing repository]
        Repository --> Database[(SQLite database)]
        Initializer[Database initializer] --> Database
```

## Search endpoint

`GET /api/listings` accepts the following query parameters:

| Parameter | Required | Behavior |
| --- | --- | --- |
| `minPrice` | No | Inclusive minimum list price |
| `maxPrice` | No | Inclusive maximum list price |
| `minBedrooms` | No | Minimum bedroom count |
| `city` | No | Trimmed, case-insensitive exact city match |
| `keyword` | No | Trimmed, case-insensitive substring match in `description` |
| `targetBudget` | Yes | Positive budget used for relevance ranking |
| `page` | Yes | One-based result page |
| `pageSize` | Yes | Positive page size, bounded by `app.listings.search.max-page-size` |
| `sortBy` | No | `IDS`, `ADDRESS`, `LOCATION`, `PRICE`, `LISTED_DATE`, `BEDROOMS`, `BATHROOMS`, `SQFT`, `DESCRIPTION`, `STATUS`, or `RELEVANCE`; defaults to `RELEVANCE` |
| `sortDirection` | No | `ASC` or `DESC`; defaults to `DESC` |

Interactive API documentation is available at
[Swagger UI](http://localhost:8080/swagger-ui/index.html) while the backend is running.

Example:

```text
GET /api/listings?city=Vienna&minPrice=400000&maxPrice=600000&minBedrooms=3&keyword=yard&targetBudget=500000&page=1&pageSize=10&sortBy=PRICE&sortDirection=DESC
```

Sorting is applied across all matching listings before pagination. `RELEVANCE` uses the default relevance ranking. The response contains `results`, `page`, `pageSize`, `totalResults`, and `totalPages`. Each result has a `listing` and its `relevanceScore`. An out-of-range page returns an empty `results` array with the matching totals. A valid search with no city matches returns HTTP 200 and an empty page. Invalid values return HTTP 400 with a Problem Details `detail` message.

`GET /api/listings/filter-options` returns the distinct stored cities and bedroom counts, plus the current minimum and maximum listing prices for building search controls from database values.

## Listing endpoints

Create a listing with `POST /api/listings`. The request body is a listing JSON
object. A successful request returns HTTP 201. The composite key is `source` and
`id`; duplicate keys return HTTP 409. Numeric values cannot be negative, and
`status` must be `active`, `pending`, or `sold`.

```bash
curl -X POST http://localhost:8080/api/listings \
        -H 'Content-Type: application/json' \
        -d '{"id":"A1","source":"MLS_A","address":"1 Main St","city":"Austin","state":"TX","zip":"78701","price":450000,"bedrooms":3,"bathrooms":2.0,"sqft":1200,"latitude":30.0,"longitude":-97.0,"listedDate":"2026-09-01","status":"active","description":"Fenced yard"}'
```

Retrieve a listing with `GET /api/listings/{source}/{id}`. A missing listing
returns HTTP 404 with a Problem Details response.

```bash
curl http://localhost:8080/api/listings/MLS_A/A1
```

## Ranking

Price fit is clamped to the range 0 through 1:

```text
budgetFit = max(0, 1 - abs(price - targetBudget) / targetBudget)
```

Recency decays exponentially from the listing date; future dates are treated as age zero, and missing dates receive zero recency:

```text
recency = exp(-max(ageDays, 0) / recencyWindowDays)
score = 100 * (budgetWeight * budgetFit + recencyWeight * recency)
        / (budgetWeight + recencyWeight)
```

The configured weights and recency window are in `application.properties`. The score is rounded to two decimal places. Results are ordered by score descending, then listed date descending, source ascending, and ID ascending for deterministic ties. Listings without a price receive zero budget fit.

## Run

From `backend/`:

```bash
./mvnw spring-boot:run
```

## Tests and coverage

Run the complete test suite:

```bash
./mvnw test
```

Run tests, Checkstyle, PMD, and generate the JaCoCo report:

```bash
./mvnw verify
```

The build enforces 100% JaCoCo coverage for instructions, branches, lines, and
methods.

[Open the backend coverage report](target/site/jacoco/index.html)

To open the report over HTTP, run `./mvnw verify` from `backend/`, then start a
static server from the repository root:

```bash
python3 -m http.server 4175 --directory backend/target/site/jacoco
```

The report is then available at
[http://localhost:4175/index.html](http://localhost:4175/index.html).

The backend uses a local SQLite database at `./listings.db`. On first startup it
creates the schema and imports `src/main/resources/data/sample_listings.json`.
The seed runs only while the database has no listings, so existing local data is
left untouched. Override the database file with `LISTINGS_DB_PATH` and the seed
resource with `LISTINGS_JSON_RESOURCE`.

No containers, AWS account, or external search service are required. To reset the
demo database, stop the backend and remove `listings.db`; it will be recreated
and seeded on the next start.

SQLite is intended for this local exercise and is not a replacement for a
production database with concurrent write workloads.
