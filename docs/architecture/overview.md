# Architecture

Modular monolith:

- project — project CRUD
- openapi — import/parse
- scenario — response scenarios
- mock — HTTP mock runtime
- log — request observability
- mcp — tool surface for agents

Frontend is a Vite React SPA talking to `/api/**`.
