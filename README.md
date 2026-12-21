# MockForge

AI-Powered API Mocking, Test Data Generation & API Simulation Platform.

MockForge helps teams generate mock servers from OpenAPI, craft scenarios, simulate failures/latency, and expose capabilities to AI agents through MCP-style tools.

## What works in 0.1.0

- Project CRUD
- OpenAPI 3.x JSON/YAML import with preview
- Working mock runtime under `/m/{projectId}/**`. A servlet context path (for example `/preview`) does not change the route used for matching, `{{request.path}}`, or request logs.
- Scenario engine (priority, delay, status/body). A scenario can require query parameters via `matchQueryJson`, whole-value regular expressions via `matchQueryRegexJson`, and request headers via `matchHeadersJson`. An invalid pattern does not match. Header names are compared case-insensitively; header values are exact. The first scenario whose query and header conditions both match wins, and a blank match is the fallback. A scenario with `stickyCookie` sends that cookie set to its id, and a later request carrying the cookie stays on that scenario before query and header matching. An unknown cookie value falls through. `rateLimit` allows that many hits for the scenario id, then returns HTTP 429 with `{"error":"rate_limited"}` and skips the configured delay. Zero or a negative limit does not limit. `maxBodyBytes` rejects a larger request body with HTTP 413 and `{"error":"body_too_large"}`, skips the delay, and does not consume the rate limit. A body of exactly that size is accepted. Zero or a missing limit does not limit. `POST /api/projects/{projectId}/webhooks/callback?delayMs=` waits up to 10000 ms and returns `{"status":"accepted"}`. A non-positive delay does not wait. Response bodies may fill `{{now}}`, `{{uuid}}`, `{{request.method}}`, `{{request.path}}`, `{{request.query.name}}`, `{{request.header.X-Tenant}}`, and `{{path.id}}` from `{id}` segments on the matched route. Each `{{now}}` in one response is the same ISO-8601 instant. Each `{{uuid}}` becomes a new random UUID. Header names are matched without regard to case. A missing header becomes an empty string. A missing path name becomes an empty string. `{{request.body}}` copies the raw request body. `{{request.body.$.user.name}}` and `{{request.body.$.items[0].sku}}` read a small JSONPath subset (the leading `$` is optional). A missing field, a null, an index past the end, or a body that is not JSON becomes an empty string. Text copied from the body or a request header is not scanned for `{{uuid}}` or other placeholders. Other braces stay as text.
- Request logs with sensitive header masking. `DELETE /api/projects/{projectId}/logs?before=` removes logs strictly older than that instant. A log at that instant stays.
- Deterministic schema/example-based mock data (AI optional)
- MCP-style HTTP tools under `/api/mcp/tools`
- English + zh-CN UI
- CORS `Access-Control-Allow-Origin` from `mockforge.cors.allowed-origins`. The default `*` reflects the request `Origin`. A comma-separated list such as `http://localhost:5173, https://app.example.com` echoes that origin only when it is in the list; any other `Origin` gets no allow-origin header. `*` cannot be mixed with a specific origin, and an entry with a path is rejected.

## Stack

- Java 17 + Spring Boot 3.2
- React + TypeScript + Vite
- H2 (local default) / PostgreSQL (Docker Compose)
- Flyway, springdoc-openapi

> ADR: the development machine provides JDK 17. Spring Boot 3.2 on Java 17 is the documented MVP choice until JDK 21 is available.

## Quick start

```bash
cd backend
mvn spring-boot:run
```

API: http://localhost:8080  
UI (dev): `cd frontend && npm install && npm run dev` → http://localhost:5173  
Mock example: `GET http://localhost:8080/m/{projectId}/pets`

```bash
docker compose up --build
```

## MCP tools

See [docs/mcp/README.md](docs/mcp/README.md).

## License

Apache-2.0
