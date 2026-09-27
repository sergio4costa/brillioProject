# Brillio Listing Search

Frontend web application for searching and reviewing property listings. It provides
filters for budget, price range, bedrooms, city, and keyword, then displays ranked
results in a paginated table with loading, empty, error, and not-found states.

## Technologies

- React 19 with TypeScript.
- Vite for development and production builds.
- Material UI for the interface components.
- TanStack React Query for server state and API requests.
- React Router for application routes and the 404 page.
- Zod for runtime validation of backend responses.
- Vitest and Testing Library for unit tests.
- ESLint for code quality and formatting rules.

## High-level architecture

```mermaid
flowchart LR
    Browser[Browser] --> Frontend[React + MUI frontend]
    Frontend --> API[Spring Boot REST API]
    API --> Services[Application services]
    Services --> Repository[SQLite repository]
    Repository --> Database[(SQLite database)]
```

## Run the project

From `frontend/`:

```bash
npm install
npm run dev -- --host 127.0.0.1 --port 5174
```

Open `http://127.0.0.1:5174` in the browser.

The Vite development server proxies `/api` requests to the backend at
`http://localhost:8080`. Start the backend separately from `backend/`:

```bash
./mvnw spring-boot:run
```

To target another backend, set `VITE_API_URL` before starting Vite, for example
`VITE_API_URL=http://localhost:8081`.

## Run tests

Run the unit tests:

```bash
npm test
```

Run tests in watch mode:

```bash
npm run test:watch
```

## Coverage report

Generate the unit test coverage report:

```bash
npm run test:coverage
```

The command enforces 100% coverage for statements, branches, functions, and lines.
Bootstrap files, test setup, and type-only files are intentionally excluded from
the production-code coverage scope.

[Open the frontend coverage report](coverage/index.html)

With the Vite dev server running on port 5174, the report is also available at
[http://localhost:5174/coverage/index.html](http://localhost:5174/coverage/index.html).

## Validation

```bash
npm run lint
npm run build
```
