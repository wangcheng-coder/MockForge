package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockforge.mock.StickyCookie;
import com.mockforge.scenario.ScenarioEntity;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StickyCookieTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void readsOneCookieAndIgnoresADifferentName() {
        assertEquals("12", StickyCookie.read("other=1; mf-scenario=12", "mf-scenario"));
        assertNull(StickyCookie.read("MF-Scenario=12", "mf-scenario"));
        assertNull(StickyCookie.read("mf-scenario=", "mf-scenario"));
        assertNull(StickyCookie.read(null, "mf-scenario"));
        assertNull(StickyCookie.read("mf-scenario=12", "bad name"));
    }

    @Test
    void stickyCookieWinsOverQueryMatchAndUnknownIdsFallThrough() {
        ScenarioEntity open = scenario(1L, null, "open");
        open.setMatchQueryJson("{\"status\":\"open\"}");
        ScenarioEntity held = scenario(12L, "mf-scenario", "held");
        held.setMatchQueryJson("{\"status\":\"held\"}");
        List<ScenarioEntity> scenarios = List.of(open, held);
        Map<String, String[]> query = Map.of("status", new String[] {"open"});

        ScenarioEntity stuck = StickyCookie.prefer(scenarios, "mf-scenario=12", query, Map.of(), mapper);
        assertEquals("held", stuck.getName());

        ScenarioEntity fresh = StickyCookie.prefer(scenarios, "mf-scenario=99", query, Map.of(), mapper);
        assertEquals("open", fresh.getName());

        ScenarioEntity unnamed = scenario(7L, " ", "unnamed");
        unnamed.setMatchQueryJson("{\"status\":\"nope\"}");
        assertEquals(
                "open",
                StickyCookie.prefer(List.of(unnamed, open), "mf-scenario=7", query, Map.of(), mapper).getName());
        assertNull(StickyCookie.setCookie(unnamed));
        assertEquals("mf-scenario=12", StickyCookie.setCookie(held));
        assertNull(StickyCookie.setCookie(scenario(null, "mf-scenario", "missing-id")));
    }

    private static ScenarioEntity scenario(Long id, String cookie, String name) {
        ScenarioEntity entity = new ScenarioEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setStickyCookie(cookie);
        return entity;
    }
}
