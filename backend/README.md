# Listings API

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

Example:

```text
GET /api/listings?city=Vienna&minPrice=400000&maxPrice=600000&minBedrooms=3&keyword=yard&targetBudget=500000&page=1&pageSize=10
```

The response contains `results`, `page`, `pageSize`, `totalResults`, and `totalPages`. Each result has a `listing` and its `relevanceScore`. An out-of-range page returns an empty `results` array with the matching totals. A valid search with no city matches returns HTTP 200 and an empty page. Invalid values return HTTP 400 with a Problem Details `detail` message.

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
./mvnw test
```

## VS Code Debugging

Open the workspace root (`Brillio`) in VS Code, select `Debug Full Stack` in the
Run and Debug view, and press F5. The backend debug target listens on port 8081
and uses a separate database at `backend/target/listings-debug.db`; the frontend
debug target starts Vite on port 5174 and launches Chrome. These ports and the
debug database keep the debug session separate from regular instances.

Use `Debug Backend (SQLite)` or `Debug Frontend (Vite)` to launch either side
independently. Java debugging requires the Java extension pack; browser debugging
uses VS Code's built-in JavaScript debugger. The frontend is currently the Vite
starter screen and does not yet call the listings API.

The backend uses a local SQLite database at `./listings.db`. On first startup it
creates the schema and imports `src/main/resources/data/sample_listings.json`.
The seed runs only while the database has no listings, so existing local data is
left untouched. Override the database file with `LISTINGS_DB_PATH` and the seed
resource with `LISTINGS_JSON_RESOURCE`.

No containers, AWS account, or external search service are required. To reset the
demo database, stop the backend and remove `listings.db`; it will be recreated
and seeded on the next start.
