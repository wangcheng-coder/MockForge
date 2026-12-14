package com.mockforge.mock;

import java.util.Map;
import java.util.regex.Pattern;

public final class QueryEcho {
    public static final String HEADER = "X-Mock-Query";
    private static final Pattern TOKEN = Pattern.compile("[A-Za-z][A-Za-z0-9_-]{0,39}");

    private QueryEcho() {}

    public static String normalize(String name) {
        if (name == null) {
            return null;
        }
        String token = name.trim();
        if (!TOKEN.matcher(token).matches()) {
            return null;
        }
        return token;
    }

    public static String value(Map<String, String[]> query, String name) {
        String token = normalize(name);
        if (token == null || query == null) {
            return "";
        }
        String[] values = query.get(token);
        if (values == null || values.length == 0 || values[0] == null) {
            return "";
        }
        return values[0];
    }

    public static Map<String, String> header(Map<String, String[]> query, String name) {
        String token = normalize(name);
        if (token == null) {
            return Map.of();
        }
        return Map.of(HEADER, value(query, token));
    }
}
