# Brillio Listing Search

React and TypeScript frontend for the Brillio listing search service.

## Development

From `frontend/`:

```bash
npm install
npm run dev -- --host 127.0.0.1 --port 5174
```

The Vite development server proxies `/api` requests to the backend at
`http://localhost:8080`.

## Validation

```bash
npm run lint
npm run test
npm run build
```

## Routes

- `/` lists properties and provides the search filters.
- Any unknown route displays the 404 page.
