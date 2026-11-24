package com.mockforge.mock;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockforge.scenario.ScenarioEntity;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ScenarioSelector {
    private ScenarioSelector() {}

    public static ScenarioEntity select(List<ScenarioEntity> scenarios, Map<String, String[]> query, ObjectMapper mapper) {
        if (scenarios == null) {
            return null;
        }
        for (ScenarioEntity scenario : scenarios) {
            if (matches(scenario.getMatchQueryJson(), query, mapper)) {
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
}
