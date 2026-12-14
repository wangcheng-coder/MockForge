package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockforge.mock.StickyHeader;
import com.mockforge.scenario.ScenarioEntity;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StickyHeaderTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void stickyHeaderWinsOverQueryAndCookieAndUnknownIdsFallThrough() {
        ScenarioEntity open = scenario(1L, null, "open");
        open.setMatchQueryJson("{\"status\":\"open\"}");
        open.setStickyCookie("mf-scenario");
        ScenarioEntity held = scenario(12L, "X-Mock-Session", "held");
        held.setMatchQueryJson("{\"status\":\"held\"}");
        List<ScenarioEntity> scenarios = List.of(open, held);
        Map<String, String[]> query = Map.of("status", new String[] {"open"});

        ScenarioEntity stuck = StickyHeader.prefer(
                scenarios, Map.of("x-mock-session", "12"), "mf-scenario=1", query, mapper);
        assertEquals("held", stuck.getName());
        assertEquals("X-Mock-Session", StickyHeader.headerName(held));

        ScenarioEntity byCookie = StickyHeader.prefer(
                scenarios, Map.of(), "mf-scenario=1", query, mapper);
        assertEquals("open", byCookie.getName());

        ScenarioEntity fresh = StickyHeader.prefer(
                scenarios, Map.of("X-Mock-Session", "99"), null, query, mapper);
        assertEquals("open", fresh.getName());

        ScenarioEntity unnamed = scenario(7L, " ", "unnamed");
        assertNull(StickyHeader.headerName(unnamed));
        assertNull(StickyHeader.normalize("1session"));
        assertNull(StickyHeader.normalize("has space"));
        assertNull(StickyHeader.value(Map.of("X-Mock-Session", " "), "X-Mock-Session"));
        assertEquals("12", StickyHeader.value(Map.of("X-MOCK-SESSION", "12"), " X-Mock-Session "));
    }

    private static ScenarioEntity scenario(Long id, String header, String name) {
        ScenarioEntity entity = new ScenarioEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setStickyHeader(header);
        return entity;
    }
}
