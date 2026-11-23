package com.mockforge.openapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public final class MockDataFactory {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private MockDataFactory() {}

    public static String fromSchema(String schemaJson) {
        if (schemaJson == null || schemaJson.isBlank()) {
            return "{\"message\":\"ok\"}";
        }
        try {
            JsonNode schema = MAPPER.readTree(schemaJson);
            return MAPPER.writeValueAsString(fromSchemaNode(schema));
        } catch (Exception ex) {
            return "{\"message\":\"ok\"}";
        }
    }

    private static JsonNode fromSchemaNode(JsonNode schema) {
        if (schema == null || schema.isMissingNode()) {
            return MAPPER.getNodeFactory().textNode("sample");
        }
        if (schema.has("example")) {
            return schema.get("example");
        }
        if (schema.has("default")) {
            return schema.get("default");
        }
        String type = schema.path("type").asText("object");
        return switch (type) {
            case "object" -> objectFrom(schema);
            case "array" -> {
                ArrayNode arr = MAPPER.createArrayNode();
                arr.add(fromSchemaNode(schema.path("items")));
                yield arr;
            }
            case "integer", "number" -> MAPPER.getNodeFactory().numberNode(schema.path("minimum").asInt(1));
            case "boolean" -> MAPPER.getNodeFactory().booleanNode(true);
            case "string" -> {
                if (schema.has("enum") && schema.get("enum").isArray() && !schema.get("enum").isEmpty()) {
                    yield schema.get("enum").get(0);
                }
                String format = schema.path("format").asText("");
                yield MAPPER.getNodeFactory().textNode(switch (format) {
                    case "date" -> "2026-01-01";
                    case "date-time" -> "2026-01-01T00:00:00Z";
                    case "email" -> "user@example.com";
                    case "uuid" -> "00000000-0000-4000-8000-000000000001";
                    default -> schema.path("title").asText("sample");
                });
            }
            default -> MAPPER.getNodeFactory().textNode("sample");
        };
    }

    private static ObjectNode objectFrom(JsonNode schema) {
        ObjectNode obj = MAPPER.createObjectNode();
        JsonNode props = schema.path("properties");
        if (props.isObject()) {
            props.fields().forEachRemaining(e -> obj.set(e.getKey(), fromSchemaNode(e.getValue())));
        }
        if (obj.isEmpty()) {
            obj.put("id", 1);
            obj.put("name", "sample");
        }
        return obj;
    }
}
