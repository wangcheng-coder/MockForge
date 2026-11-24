package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockforge.mock.ScenarioSelector;
import com.mockforge.scenario.ScenarioEntity;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ScenarioSelectorTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void prefersTheFirstScenarioWhoseQueryMatches() {
        ScenarioEntity specific = scenario("{\"status\":\"open\"}", "open");
        ScenarioEntity fallback = scenario(null, "fallback");
        ScenarioEntity selected = ScenarioSelector.select(
                List.of(specific, fallback), Map.of("status", new String[] {"open"}), mapper);
        assertEquals("open", selected.getName());
        ScenarioEntity other = ScenarioSelector.select(
                List.of(specific, fallback), Map.of("status", new String[] {"closed"}), mapper);
        assertEquals("fallback", other.getName());
        assertNull(ScenarioSelector.select(List.of(specific), Map.of(), mapper));
    }

    private static ScenarioEntity scenario(String match, String name) {
        ScenarioEntity entity = new ScenarioEntity();
        entity.setName(name);
        entity.setMatchQueryJson(match);
        return entity;
    }
}
