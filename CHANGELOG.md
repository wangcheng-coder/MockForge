# Changelog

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
