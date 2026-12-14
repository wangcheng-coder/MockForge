package com.mockforge.mcp;

import com.mockforge.log.RequestLogRepository;
import com.mockforge.openapi.ApiEndpointRepository;
import com.mockforge.project.ProjectService;
import com.mockforge.scenario.ScenarioController;
import com.mockforge.scenario.ScenarioRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mcp")
public class McpController {
    private final ProjectService projectService;
    private final ApiEndpointRepository endpointRepository;
    private final ScenarioRepository scenarioRepository;
    private final RequestLogRepository logRepository;
    private final ScenarioController scenarioController;

    public McpController(
            ProjectService projectService,
            ApiEndpointRepository endpointRepository,
            ScenarioRepository scenarioRepository,
            RequestLogRepository logRepository,
            ScenarioController scenarioController) {
        this.projectService = projectService;
        this.endpointRepository = endpointRepository;
        this.scenarioRepository = scenarioRepository;
        this.logRepository = logRepository;
        this.scenarioController = scenarioController;
    }

    @GetMapping("/tools")
    public List<Map<String, Object>> tools() {
        return List.of(
                tool("list_projects", "List mock projects", Map.of()),
                tool("list_apis", "List APIs in a project", Map.of("projectId", "number")),
                tool("get_api_schema", "Get API endpoint schema", Map.of("projectId", "number", "apiId", "number")),
                tool("list_scenarios", "List scenarios", Map.of("projectId", "number")),
                tool("create_scenario", "Create a scenario", Map.of("projectId", "number", "endpointId", "number", "name", "string")),
                tool("get_mock_logs", "Get recent mock request logs", Map.of("projectId", "number")));
    }

    @PostMapping("/tools/{name}")
    public Object call(@PathVariable String name, @RequestBody(required = false) Map<String, Object> args) {
        Map<String, Object> a = args == null ? Map.of() : args;
        return switch (name) {
            case "list_projects" -> projectService.list();
            case "list_apis" -> endpointRepository.findByProjectIdOrderByPathAsc(longArg(a, "projectId"));
            case "get_api_schema" -> endpointRepository.findById(longArg(a, "apiId")).orElseThrow();
            case "list_scenarios" -> scenarioRepository.findByProjectIdOrderByPriorityAsc(longArg(a, "projectId"));
            case "create_scenario" -> scenarioController.create(
                    longArg(a, "projectId"),
                    new ScenarioController.CreateRequest(
                            longArg(a, "endpointId"),
                            String.valueOf(a.getOrDefault("name", "MCP scenario")),
                            a.get("priority") == null ? 100 : ((Number) a.get("priority")).intValue(),
                            a.get("statusCode") == null ? 200 : ((Number) a.get("statusCode")).intValue(),
                            a.get("delayMs") == null ? 0 : ((Number) a.get("delayMs")).intValue(),
                            a.get("responseHeadersJson") == null ? null : String.valueOf(a.get("responseHeadersJson")),
                            a.get("responseBodyJson") == null ? "{\"ok\":true}" : String.valueOf(a.get("responseBodyJson")),
                            true,
                            a.get("matchQueryJson") == null ? null : String.valueOf(a.get("matchQueryJson")),
                            a.get("matchQueryRegexJson") == null ? null : String.valueOf(a.get("matchQueryRegexJson")),
                            a.get("matchHeadersJson") == null ? null : String.valueOf(a.get("matchHeadersJson")),
                            a.get("stickyCookie") == null ? null : String.valueOf(a.get("stickyCookie")),
                            a.get("rateLimit") == null ? 0 : ((Number) a.get("rateLimit")).intValue(),
                            a.get("maxBodyBytes") == null ? 0 : ((Number) a.get("maxBodyBytes")).intValue(),
                            a.get("echoQuery") == null ? null : String.valueOf(a.get("echoQuery")),
                            a.get("stickyHeader") == null ? null : String.valueOf(a.get("stickyHeader")),
                            Boolean.TRUE.equals(a.get("gzipBody")),
                            a.get("echoHeader") == null ? null : String.valueOf(a.get("echoHeader"))));
            case "get_mock_logs" -> logRepository.findTop100ByProjectIdOrderByCreatedAtDesc(longArg(a, "projectId"));
            default -> Map.of("error", "Unknown tool", "name", name);
        };
    }

    private static Map<String, Object> tool(String name, String description, Map<String, String> input) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("description", description);
        m.put("inputSchema", input);
        return m;
    }

    private static long longArg(Map<String, Object> args, String key) {
        Object v = args.get(key);
        if (v == null) {
            throw new IllegalArgumentException("Missing argument: " + key);
        }
        return ((Number) v).longValue();
    }
}
