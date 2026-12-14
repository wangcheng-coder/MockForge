package com.mockforge.mock;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads a small JSONPath subset: {@code $.user.name} and {@code $.items[0].sku}.
 * A leading {@code $} is optional. Missing nodes, nulls, and invalid JSON become an empty string.
 */
public final class JsonBodyPath {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Pattern TOKEN = Pattern.compile("\\.([A-Za-z_][A-Za-z0-9_-]*)|\\[(\\d+)\\]");

    private JsonBodyPath() {}

    public static String read(String json, String path) {
        if (json == null || json.isBlank() || path == null || path.isBlank()) {
            return "";
        }
        String spec = path.trim();
        if (spec.startsWith("$")) {
            spec = spec.substring(1);
        }
        if (spec.isEmpty()) {
            return "";
        }
        if (!spec.startsWith(".") && !spec.startsWith("[")) {
            spec = "." + spec;
        }
        JsonNode node;
        try {
            node = MAPPER.readTree(json);
        } catch (Exception ex) {
            return "";
        }
        Matcher matcher = TOKEN.matcher(spec);
        int end = 0;
        while (matcher.find()) {
            if (matcher.start() != end) {
                return "";
            }
            end = matcher.end();
            if (matcher.group(1) != null) {
                if (node == null || !node.isObject()) {
                    return "";
                }
                node = node.get(matcher.group(1));
            } else {
                if (node == null || !node.isArray()) {
                    return "";
                }
                int index;
                try {
                    index = Integer.parseInt(matcher.group(2));
                } catch (NumberFormatException ex) {
                    return "";
                }
                if (index >= node.size()) {
                    return "";
                }
                node = node.get(index);
            }
            if (node == null || node.isNull()) {
                return "";
            }
        }
        if (end != spec.length() || end == 0) {
            return "";
        }
        if (node.isValueNode()) {
            return node.asText();
        }
        try {
            return MAPPER.writeValueAsString(node);
        } catch (Exception ex) {
            return "";
        }
    }
}
