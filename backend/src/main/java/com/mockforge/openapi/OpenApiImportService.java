package com.mockforge.openapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.mockforge.project.ProjectService;
import com.mockforge.scenario.ScenarioEntity;
import com.mockforge.scenario.ScenarioRepository;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OpenApiImportService {
    private final ObjectMapper jsonMapper;
    private final ObjectMapper yamlMapper;
    private final ApiEndpointRepository endpointRepository;
    private final ScenarioRepository scenarioRepository;
    private final ProjectService projectService;

    public OpenApiImportService(
            ObjectMapper jsonMapper,
            ApiEndpointRepository endpointRepository,
            ScenarioRepository scenarioRepository,
            ProjectService projectService) {
        this.jsonMapper = jsonMapper;
        this.yamlMapper = new ObjectMapper(new YAMLFactory());
        this.endpointRepository = endpointRepository;
        this.scenarioRepository = scenarioRepository;
        this.projectService = projectService;
    }

    public ImportPreview preview(String content) {
        JsonNode root = parse(content);
        List<EndpointPreview> endpoints = extract(root);
        List<String> warnings = new ArrayList<>();
        if (!root.has("openapi") && !root.has("swagger")) {
            warnings.add("Missing openapi/swagger version field");
        }
        String version = text(root, "openapi");
        if (version == null) {
            version = text(root, "swagger");
        }
        if (version != null && version.startsWith("2.")) {
            warnings.add("Swagger 2.0 support is limited; prefer OpenAPI 3.x");
        }
        return new ImportPreview(version, endpoints, warnings);
    }

    @Transactional
    public ImportResult apply(Long projectId, String content, boolean replaceExisting) {
        projectService.require(projectId);
        ImportPreview preview = preview(content);
        if (replaceExisting) {
            List<ApiEndpointEntity> existing = endpointRepository.findByProjectIdOrderByPathAsc(projectId);
            for (ApiEndpointEntity e : existing) {
                scenarioRepository.deleteByEndpointId(e.getId());
            }
            endpointRepository.deleteAll(existing);
        }
        int created = 0;
        for (EndpointPreview ep : preview.endpoints()) {
            ApiEndpointEntity entity = new ApiEndpointEntity();
            entity.setProjectId(projectId);
            entity.setMethod(ep.method());
            entity.setPath(ep.path());
            entity.setOperationId(ep.operationId());
            entity.setSummary(ep.summary());
            entity.setRequestSchemaJson(ep.requestSchemaJson());
            entity.setResponseSchemaJson(ep.responseSchemaJson());
            entity.setExampleJson(ep.exampleJson());
            entity = endpointRepository.save(entity);

            ScenarioEntity scenario = new ScenarioEntity();
            scenario.setProjectId(projectId);
            scenario.setEndpointId(entity.getId());
            scenario.setName("Default success");
            scenario.setPriority(100);
            scenario.setStatusCode(ep.defaultStatus());
            scenario.setDelayMs(0);
            scenario.setResponseHeadersJson("{\"Content-Type\":\"application/json\"}");
            scenario.setResponseBodyJson(ep.exampleJson() != null ? ep.exampleJson() : MockDataFactory.fromSchema(ep.responseSchemaJson()));
            scenario.setEnabled(true);
            scenarioRepository.save(scenario);
            created++;
        }
        return new ImportResult(created, preview.warnings());
    }

    private JsonNode parse(String content) {
        if (content == null || content.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OpenAPI content is required");
        }
        try {
            String trimmed = content.trim();
            if (trimmed.startsWith("{")) {
                return jsonMapper.readTree(trimmed);
            }
            return yamlMapper.readTree(trimmed);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid OpenAPI document: " + ex.getMessage());
        }
    }

    private List<EndpointPreview> extract(JsonNode root) {
        JsonNode paths = root.path("paths");
        List<EndpointPreview> list = new ArrayList<>();
        if (!paths.isObject()) {
            return list;
        }
        Iterator<Map.Entry<String, JsonNode>> pathFields = paths.fields();
        while (pathFields.hasNext()) {
            Map.Entry<String, JsonNode> pathEntry = pathFields.next();
            String path = pathEntry.getKey();
            JsonNode ops = pathEntry.getValue();
            Iterator<Map.Entry<String, JsonNode>> opFields = ops.fields();
            while (opFields.hasNext()) {
                Map.Entry<String, JsonNode> opEntry = opFields.next();
                String method = opEntry.getKey().toUpperCase(Locale.ROOT);
                if (!List.of("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS").contains(method)) {
                    continue;
                }
                JsonNode op = opEntry.getValue();
                String operationId = text(op, "operationId");
                String summary = text(op, "summary");
                JsonNode responses = op.path("responses");
                String code = preferredResponseKey(responses);
                JsonNode responseNode = code == null ? null : responses.get(code);
                int status = representativeStatus(code);
                String responseSchema = null;
                String example = null;
                if (responseNode != null) {
                    JsonNode contentNode = responseNode.path("content").path("application/json");
                    if (!contentNode.isMissingNode()) {
                        JsonNode schema = contentNode.path("schema");
                        if (!schema.isMissingNode()) {
                            responseSchema = schema.toString();
                        }
                        JsonNode ex = contentNode.get("example");
                        if (ex != null && !ex.isNull()) {
                            example = ex.toString();
                        } else if (contentNode.path("examples").isObject() && contentNode.path("examples").fieldNames().hasNext()) {
                            String first = contentNode.path("examples").fieldNames().next();
                            JsonNode val = contentNode.path("examples").path(first).path("value");
                            if (!val.isMissingNode()) {
                                example = val.toString();
                            }
                        }
                    }
                }
                String requestSchema = null;
                JsonNode reqContent = op.path("requestBody").path("content").path("application/json").path("schema");
                if (!reqContent.isMissingNode()) {
                    requestSchema = reqContent.toString();
                }
                list.add(new EndpointPreview(method, path, operationId, summary, requestSchema, responseSchema, example, status));
            }
        }
        return list;
    }

    // Prefer a concrete success response to a wildcard or an error listed first.
    private static String preferredResponseKey(JsonNode responses) {
        if (responses.has("200")) return "200";
        if (responses.has("201")) return "201";
        String fallback = null;
        for (var keys = responses.fieldNames(); keys.hasNext();) {
            String key = keys.next();
            if (key.matches("2[0-9]{2}")) return key;
            if (fallback == null) fallback = key;
        }
        return responses.has("2XX") ? "2XX" : fallback;
    }

    private static int representativeStatus(String code) {
        if (code != null && code.matches("[1-5][0-9]{2}")) return Integer.parseInt(code);
        if (code != null && code.matches("[1-5]XX")) return (code.charAt(0) - '0') * 100;
        return 200;
    }

    private static String text(JsonNode node, String field) {
        JsonNode v = node.get(field);
        return v == null || v.isNull() ? null : v.asText();
    }

    public record EndpointPreview(
            String method,
            String path,
            String operationId,
            String summary,
            String requestSchemaJson,
            String responseSchemaJson,
            String exampleJson,
            int defaultStatus) {}

    public record ImportPreview(String openapiVersion, List<EndpointPreview> endpoints, List<String> warnings) {}

    public record ImportResult(int createdEndpoints, List<String> warnings) {}
}
