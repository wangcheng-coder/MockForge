package com.mockforge.openapi;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MockDataFactory {
    private static final ObjectMapper MAPPER = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);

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
        if (schema.has("const")) {
            return schema.get("const");
        }
        if (schema.has("default")) {
            return schema.get("default");
        }
        JsonNode allowed = schema.path("enum");
        if (allowed.isArray() && !allowed.isEmpty()) {
            return allowed.get(0);
        }
        String type = schema.path("type").asText("object");
        return switch (type) {
            case "null" -> MAPPER.getNodeFactory().nullNode();
            case "object" -> objectFrom(schema);
            case "array" -> {
                ArrayNode arr = MAPPER.createArrayNode();
                arr.add(fromSchemaNode(schema.path("items")));
                yield arr;
            }
            case "integer", "number" -> numericExample(schema, "integer".equals(type));
            case "boolean" -> MAPPER.getNodeFactory().booleanNode(true);
            case "string" -> {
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

    private static JsonNode numericExample(JsonNode schema, boolean integer) {
        JsonNode min = schema.path("minimum");
        JsonNode max = schema.path("maximum");
        BigDecimal value = min.isNumber() ? min.decimalValue() : BigDecimal.ONE;
        if (integer) {
            value = value.setScale(0, RoundingMode.CEILING);
        }
        if (max.isNumber() && value.compareTo(max.decimalValue()) > 0) {
            value = integer ? max.decimalValue().setScale(0, RoundingMode.FLOOR) : max.decimalValue();
        }
        return integer ? MAPPER.getNodeFactory().numberNode(value.toBigIntegerExact())
                : MAPPER.getNodeFactory().numberNode(value);
    }

    private static ObjectNode objectFrom(JsonNode schema) {
        ObjectNode obj = MAPPER.createObjectNode();
        JsonNode props = schema.path("properties");
        if (props.isObject()) {
            props.fields().forEachRemaining(e -> obj.set(e.getKey(), fromSchemaNode(e.getValue())));
        }
        JsonNode additionalProperties = schema.path("additionalProperties");
        if (obj.isEmpty() && additionalProperties.isObject()) {
            obj.set("key", fromSchemaNode(additionalProperties));
        } else if (obj.isEmpty() && !(additionalProperties.isBoolean() && !additionalProperties.booleanValue())) {
            obj.put("id", 1);
            obj.put("name", "sample");
        }
        return obj;
    }
}
