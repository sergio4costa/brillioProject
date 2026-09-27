# Brillio - Listing Search Service

Web application for searching and reviewing property listings, with results ranked by relevance.

## Technologies

- **Backend:** Java 21, Spring Boot, Spring Web MVC, and Spring JDBC; REST API documented with OpenAPI.
- **Frontend:** React 19, TypeScript, Vite, Material UI, TanStack Query, React Router, and Zod.
- **Database:** SQLite, accessed through JDBC.

## Testing and Code Quality

- **Backend:** JUnit and Spring Boot Test for automated tests; JaCoCo for coverage; Checkstyle for Java style checks; and PMD for static analysis.
- **Frontend:** Vitest and React Testing Library for tests; V8-based coverage via `@vitest/coverage-v8`; and ESLint with stylistic rules for TypeScript and React.

## High-Level Architecture

```mermaid
flowchart LR
    Browser[Browser<br/>React + TypeScript] -->|HTTP / JSON| API[REST API<br/>Java + Spring Boot]
    API -->|JDBC| Database[(SQLite)]
```

## AI-Assisted Development

GitHub Copilot in VS Code was used in Agent mode, with model selection set to **Auto**. It assisted with exploring implementation options, setting up dependencies, and drafting code and tests. I directed the work, reviewed and refined suggestions before incorporating them, and retained control of all technical decisions and the final implementation.

## Database Trade-offs

SQLite was chosen because the current scope is limited and queries combine relational filters, pagination, and sorting. SQL handles these needs while keeping the project simple, without requiring a separately managed database server or search service.

SQLite is an embedded database and fits this use case, but it is not designed to horizontally scale large workloads or heavy concurrent writes. For a larger product, **DynamoDB** could provide managed horizontal scaling for persistence, while **OpenSearch** could support full-text search and more demanding search queries. This architecture can scale better for those needs, but requires modeling DynamoDB access patterns up front and operating a separate search index. It is not a drop-in replacement for the current SQL queries.

## Run, Test, and Reports

Start the backend from `backend/`:

```bash
./mvnw spring-boot:run
```

With the backend running, open [Swagger UI](http://localhost:8080/swagger-ui/index.html).

Start the frontend from `frontend/`:

```bash
npm install
npm run dev -- --host 127.0.0.1 --port 5174
```

Open the [frontend application](http://localhost:5174/). The dev server proxies API requests to `http://localhost:8080`.

Run backend tests from `backend/`:

```bash
./mvnw test
```

Run backend tests, Checkstyle, PMD, and the JaCoCo 100% coverage gate:

```bash
./mvnw clean verify
```

After `verify`, serve the JaCoCo report from the repository root:

```bash
python3 -m http.server 4175 --directory backend/target/site/jacoco
```

Open the [backend coverage report](http://localhost:4175/index.html).

Run frontend tests from `frontend/`:

```bash
npm test
npm run test:coverage
npm run lint
npm run build
```

The coverage command enforces 100% statements, branches, functions, and lines. With Vite running on port 5174, open the [frontend coverage report](http://localhost:5174/coverage/index.html).

See the [backend](backend/README.md) and [frontend](frontend/README.md) READMEs for API and project-specific details.

## Author

Sergio Acosta - [iam@sergioacosta.me](mailto:iam@sergioacosta.me)
