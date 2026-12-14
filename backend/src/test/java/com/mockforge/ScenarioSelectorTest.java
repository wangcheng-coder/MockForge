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
    void matchesQueryValuesWithRegularExpressions() {
        ScenarioEntity numbered = scenario(null, "numbered");
        numbered.setMatchQueryRegexJson("{\"status\":\"^open-\\\\d+$\"}");
        ScenarioEntity fallback = scenario(null, "fallback");
        ScenarioEntity selected = ScenarioSelector.select(
                List.of(numbered, fallback), Map.of("status", new String[] {"open-42"}), mapper);
        assertEquals("numbered", selected.getName());
        ScenarioEntity prefix = ScenarioSelector.select(
                List.of(numbered, fallback), Map.of("status", new String[] {"xopen-42"}), mapper);
        assertEquals("fallback", prefix.getName());
        ScenarioEntity missing = ScenarioSelector.select(
                List.of(numbered, fallback), Map.of(), mapper);
        assertEquals("fallback", missing.getName());

        ScenarioEntity both = scenario("{\"kind\":\"pet\"}", "both");
        both.setMatchQueryRegexJson("{\"status\":\"^open-\\\\d+$\"}");
        assertEquals(
                "fallback",
                ScenarioSelector.select(
                        List.of(both, fallback), Map.of("status", new String[] {"open-1"}), mapper).getName());
        assertEquals(
                "both",
                ScenarioSelector.select(
                        List.of(both, fallback),
                        Map.of("kind", new String[] {"pet"}, "status", new String[] {"open-1"}),
                        mapper).getName());

        ScenarioEntity bad = scenario(null, "bad");
        bad.setMatchQueryRegexJson("{\"status\":\"[\"}");
        assertNull(ScenarioSelector.select(List.of(bad), Map.of("status", new String[] {"open"}), mapper));
        ScenarioEntity broken = scenario(null, "broken");
        broken.setMatchQueryRegexJson("{");
        assertNull(ScenarioSelector.select(List.of(broken), Map.of("status", new String[] {"open"}), mapper));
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
