package com.mockforge.mock;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockforge.scenario.ScenarioEntity;
import java.util.List;
import java.util.Map;

public final class StickyCookie {
    private StickyCookie() {}

    public static String read(String cookieHeader, String cookieName) {
        if (cookieHeader == null || !validName(cookieName)) {
            return null;
        }
        for (String part : cookieHeader.split(";")) {
            String piece = part.trim();
            int eq = piece.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String name = piece.substring(0, eq).trim();
            if (!name.equals(cookieName)) {
                continue;
            }
            String value = piece.substring(eq + 1).trim();
            return value.isEmpty() ? null : value;
        }
        return null;
    }

    public static ScenarioEntity prefer(
            List<ScenarioEntity> scenarios,
            String cookieHeader,
            Map<String, String[]> query,
            Map<String, String> headers,
            ObjectMapper mapper) {
        if (scenarios != null) {
            for (ScenarioEntity scenario : scenarios) {
                if (scenario == null || scenario.getId() == null || !validName(scenario.getStickyCookie())) {
                    continue;
                }
                String value = read(cookieHeader, scenario.getStickyCookie());
                if (value != null && value.equals(String.valueOf(scenario.getId()))) {
                    return scenario;
                }
            }
        }
        return ScenarioSelector.select(scenarios, query, headers, mapper);
    }

    public static String setCookie(ScenarioEntity scenario) {
        if (scenario == null || scenario.getId() == null || !validName(scenario.getStickyCookie())) {
            return null;
        }
        return scenario.getStickyCookie() + "=" + scenario.getId();
    }

    static boolean validName(String name) {
        return name != null && name.matches("[A-Za-z0-9_-]+");
    }
}
