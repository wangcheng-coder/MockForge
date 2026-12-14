package com.mockforge.mock;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockforge.scenario.ScenarioEntity;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class StickyHeader {
    private static final Pattern TOKEN = Pattern.compile("[A-Za-z][A-Za-z0-9-]{0,39}");

    private StickyHeader() {}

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
            return null;
        }
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(token)) {
                String found = entry.getValue();
                if (found == null || found.isBlank()) {
                    return null;
                }
                return found.trim();
            }
        }
        return null;
    }

    public static ScenarioEntity prefer(
            List<ScenarioEntity> scenarios,
            Map<String, String> headers,
            String cookieHeader,
            Map<String, String[]> query,
            ObjectMapper mapper) {
        if (scenarios != null) {
            for (ScenarioEntity scenario : scenarios) {
                if (scenario == null || scenario.getId() == null) {
                    continue;
                }
                String name = normalize(scenario.getStickyHeader());
                if (name == null) {
                    continue;
                }
                String found = value(headers, name);
                if (found != null && found.equals(String.valueOf(scenario.getId()))) {
                    return scenario;
                }
            }
        }
        return StickyCookie.prefer(scenarios, cookieHeader, query, headers, mapper);
    }

    public static String headerName(ScenarioEntity scenario) {
        if (scenario == null || scenario.getId() == null) {
            return null;
        }
        return normalize(scenario.getStickyHeader());
    }
}
