package com.mockforge.mock;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockforge.scenario.ScenarioEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class ScenarioSelector {
    private ScenarioSelector() {}

    public static ScenarioEntity select(List<ScenarioEntity> scenarios, Map<String, String[]> query, ObjectMapper mapper) {
        return select(scenarios, query, Map.of(), mapper);
    }

    public static ScenarioEntity select(
            List<ScenarioEntity> scenarios,
            Map<String, String[]> query,
            Map<String, String> headers,
            ObjectMapper mapper) {
        if (scenarios == null) {
            return null;
        }
        for (ScenarioEntity scenario : scenarios) {
            if (matches(scenario.getMatchQueryJson(), query, mapper)
                    && matchesRegex(scenario.getMatchQueryRegexJson(), query, mapper)
                    && matchesHeaders(scenario.getMatchHeadersJson(), headers, mapper)) {
                return scenario;
            }
        }
        return null;
    }

    static boolean matches(String matchQueryJson, Map<String, String[]> query, ObjectMapper mapper) {
        if (matchQueryJson == null || matchQueryJson.isBlank()) {
            return true;
        }
        Map<String, String> expected;
        try {
            expected = mapper.readValue(matchQueryJson, new TypeReference<Map<String, String>>() {});
        } catch (Exception ex) {
            return false;
        }
        if (expected == null || expected.isEmpty()) {
            return true;
        }
        for (Map.Entry<String, String> entry : expected.entrySet()) {
            String[] actual = query == null ? null : query.get(entry.getKey());
            String value = actual == null || actual.length == 0 ? null : actual[0];
            if (!Objects.equals(entry.getValue(), value)) {
                return false;
            }
        }
        return true;
    }

    static boolean matchesRegex(String matchQueryRegexJson, Map<String, String[]> query, ObjectMapper mapper) {
        if (matchQueryRegexJson == null || matchQueryRegexJson.isBlank()) {
            return true;
        }
        Map<String, String> expected;
        try {
            expected = mapper.readValue(matchQueryRegexJson, new TypeReference<Map<String, String>>() {});
        } catch (Exception ex) {
            return false;
        }
        if (expected == null || expected.isEmpty()) {
            return true;
        }
        for (Map.Entry<String, String> entry : expected.entrySet()) {
            String pattern = entry.getValue();
            if (pattern == null || pattern.isBlank()) {
                return false;
            }
            String[] actual = query == null ? null : query.get(entry.getKey());
            String value = actual == null || actual.length == 0 || actual[0] == null ? null : actual[0];
            if (value == null) {
                return false;
            }
            try {
                if (!Pattern.compile(pattern).matcher(value).matches()) {
                    return false;
                }
            } catch (PatternSyntaxException ex) {
                return false;
            }
        }
        return true;
    }

    static boolean matchesHeaders(String matchHeadersJson, Map<String, String> headers, ObjectMapper mapper) {
        if (matchHeadersJson == null || matchHeadersJson.isBlank()) {
            return true;
        }
        Map<String, String> expected;
        try {
            expected = mapper.readValue(matchHeadersJson, new TypeReference<Map<String, String>>() {});
        } catch (Exception ex) {
            return false;
        }
        if (expected == null || expected.isEmpty()) {
            return true;
        }
        Map<String, String> actual = new HashMap<>();
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                if (entry.getKey() != null) {
                    actual.put(entry.getKey().toLowerCase(Locale.ROOT), entry.getValue());
                }
            }
        }
        for (Map.Entry<String, String> entry : expected.entrySet()) {
            if (entry.getKey() == null) {
                return false;
            }
            String value = actual.get(entry.getKey().toLowerCase(Locale.ROOT));
            if (!Objects.equals(entry.getValue(), value)) {
                return false;
            }
        }
        return true;
    }
}
