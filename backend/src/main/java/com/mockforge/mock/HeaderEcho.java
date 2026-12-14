package com.mockforge.mock;

import java.util.Map;
import java.util.regex.Pattern;

public final class HeaderEcho {
    public static final String HEADER = "X-Mock-Echo";
    private static final Pattern TOKEN = Pattern.compile("[A-Za-z][A-Za-z0-9-]{0,39}");

    private HeaderEcho() {}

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

    public static String value(Map<String, String> headers, String name) {
        String token = normalize(name);
        if (token == null || headers == null) {
            return "";
        }
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(token)) {
                return entry.getValue() == null ? "" : entry.getValue();
            }
        }
        return "";
    }

    public static Map<String, String> header(Map<String, String> headers, String name) {
        if (normalize(name) == null) {
            return Map.of();
        }
        return Map.of(HEADER, value(headers, name));
    }
}
