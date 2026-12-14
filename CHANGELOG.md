# Changelog

## 0.1.16 — 2026-12-14

### Added
- Response bodies can fill `{{randomBool}}` with `true` or `false`. Each placeholder draws its own value. Text copied from the raw request body or from a request header is not scanned for this placeholder.

## 0.1.15 — 2026-12-14

### Added
- A scenario can set `echoHeader` to a request header name. The mock response adds `X-Mock-Echo` with that header's value. Matching ignores case. A missing header sends an empty value. A blank name, or a name that is not a token, does not add the header. The response body is unchanged.

## 0.1.14 — 2026-12-14

### Added
- A scenario can set `gzipBody` to true. The mock response then sends `Content-Encoding: gzip` and a gzip-compressed UTF-8 body. False, null, HTTP 413, and HTTP 429 leave the body uncompressed and do not add that header.

## 0.1.13 — 2026-12-14

### Added
- A scenario can set `stickyHeader` to a token such as `X-Mock-Session`. The mock response sends that header with the scenario id. A later request that sends the same header stays on that enabled scenario, ahead of the sticky cookie and ahead of query and header matching. The header name is matched without regard to case. An unknown id, a blank name, or a name that is not a token falls through.

## 0.1.12 — 2026-12-14

### Added
- Response bodies can fill `{{randomInt}}` with an integer from 0 through 999. Each placeholder draws its own value. Text copied from the raw request body or from a request header is not scanned for this placeholder.

## 0.1.11 — 2026-12-14

### Added
- A scenario can set `echoQuery` to a query parameter name. The mock response adds `X-Mock-Query` with that parameter's first value. A missing parameter sends an empty value. A blank name, or a name that is not a token, does not add the header. The response body is unchanged.

## 0.1.10 — 2026-12-14

### Added
- `POST /api/projects/{projectId}/webhooks/callback?delayMs=` is a callback stub. It waits the requested delay, capped at 10000 ms, then returns `{"status":"accepted"}`. Zero, negative, or a missing delay does not wait.

## 0.1.9 — 2026-12-14

### Added
- A scenario can set `maxBodyBytes` to a positive limit. A larger request body returns HTTP 413 and `{"error":"body_too_large"}`, without applying the scenario delay or consuming the rate limit. Zero, negative, or a missing limit does not limit. A body of exactly that size is accepted.

## 0.1.8 — 2026-12-14

### Added
- `DELETE /api/projects/{projectId}/logs?before=` removes request logs whose `createdAt` is strictly before that ISO-8601 instant. A log at the exact instant, or a log with no timestamp, is kept. `before` must be an instant.

## 0.1.7 — 2026-12-14

### Added
- A scenario can set `matchQueryRegexJson` to regular expressions for query parameters. Each pattern must match the whole value. Exact `matchQueryJson` and header rules still apply. Invalid JSON or an invalid pattern does not match. A blank regex document does not add a constraint.

## 0.1.6 — 2026-12-14

### Added
- Response bodies can fill `{{now}}` with one ISO-8601 instant for that render. Text copied from the raw request body or from a request header is not scanned for this placeholder.

## 0.1.5 — 2026-12-14

### Added
- Response bodies can fill `{{uuid}}`. Each placeholder becomes a new random UUID. Text copied from the raw request body or from a request header is not scanned for this placeholder.

## 0.1.4 — 2026-12-14

### Added
- A scenario can set `rateLimit` to a positive integer. That many matching requests return the scenario response. The next requests return HTTP 429 and `{"error":"rate_limited"}`, without applying the scenario delay. Zero, negative, or a missing id does not limit.

## 0.1.3 — 2026-12-14

### Added
- A scenario can set `stickyCookie` to a token such as `mf-scenario`. The mock response sends `Set-Cookie: mf-scenario=<scenario id>`. A later request that sends that cookie stays on the same enabled scenario, ahead of query and header matching. An unknown id, a blank name, or a name that is not a token falls through to the normal match.

## 0.1.2 — 2026-12-14

### Added
- Response bodies can fill `{{request.header.X-Tenant}}`. The header name is matched without regard to case. A missing header becomes an empty string. Text copied from the raw request body is not scanned for header placeholders.

## 0.1.1 — 2026-11-24

### Fixed
- CI workflow no longer starts with a UTF-8 BOM, and the frontend install step is a real step. Actions can start the backend test job and the frontend build job.
- Migration columns use `text`, so the PostgreSQL profile can start. Long text fields are no longer mapped as PostgreSQL large objects.
- Mock routing keeps the matching path with fewer placeholders, so `/pets/search` is not captured by `/pets/{id}`.

## 0.1.0 — 2026-11-23

### Added
- Initial modular monolith with project management, OpenAPI import, mock runtime, scenarios, logs
- React console with en / zh-CN
- MCP-style tools API
- Docker Compose and GitHub Actions CI
