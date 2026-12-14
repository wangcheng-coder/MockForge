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

    @Test
    void matchesRequestHeadersIgnoringNameCase() {
        ScenarioEntity tenant = scenario(null, "tenant");
        tenant.setMatchHeadersJson("{\"X-Tenant\":\"acme\"}");
        ScenarioEntity fallback = scenario(null, "fallback");
        ScenarioEntity selected = ScenarioSelector.select(
                List.of(tenant, fallback), Map.of(), Map.of("x-tenant", "acme"), mapper);
        assertEquals("tenant", selected.getName());
        ScenarioEntity other = ScenarioSelector.select(
                List.of(tenant, fallback), Map.of(), Map.of("X-Tenant", "other"), mapper);
        assertEquals("fallback", other.getName());
    }

    @Test
    void requiresBothQueryAndHeaders() {
        ScenarioEntity both = scenario("{\"status\":\"open\"}", "both");
        both.setMatchHeadersJson("{\"X-Tenant\":\"acme\"}");
        ScenarioEntity fallback = scenario(null, "fallback");
        Map<String, String[]> open = Map.of("status", new String[] {"open"});
        assertEquals(
                "fallback",
                ScenarioSelector.select(List.of(both, fallback), open, Map.of("X-Tenant", "nope"), mapper).getName());
        assertEquals(
                "both",
                ScenarioSelector.select(List.of(both, fallback), open, Map.of("x-tenant", "acme"), mapper).getName());
    }

    @Test
    void invalidHeaderJsonDoesNotMatch() {
        ScenarioEntity bad = scenario(null, "bad");
        bad.setMatchHeadersJson("{");
        assertNull(ScenarioSelector.select(List.of(bad), Map.of(), Map.of(), mapper));
    }

    private static ScenarioEntity scenario(String match, String name) {
        ScenarioEntity entity = new ScenarioEntity();
        entity.setName(name);
        entity.setMatchQueryJson(match);
        return entity;
    }
}
