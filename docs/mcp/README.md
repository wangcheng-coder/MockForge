# MCP-style tools

HTTP JSON tools for AI clients (Spring AI MCP transport planned).

`GET /api/mcp/tools` — list tools  
`POST /api/mcp/tools/{name}` — invoke tool

Tools: `list_projects`, `list_apis`, `get_api_schema`, `list_scenarios`, `create_scenario`, `get_mock_logs`.

Example Cursor config:

```json
{
  "mcpServers": {
    "mockforge": {
      "url": "http://localhost:8080/api/mcp"
    }
  }
}
```
