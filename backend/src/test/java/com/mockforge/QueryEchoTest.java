package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.mock.QueryEcho;
import java.util.Map;
import org.junit.jupiter.api.Test;

class QueryEchoTest {
    @Test
    void echoesTheFirstQueryValueAsAHeader() {
        Map<String, String[]> query = Map.of("tenant", new String[] {"acme", "other"});
        assertEquals("acme", QueryEcho.value(query, "tenant"));
        assertEquals(Map.of(QueryEcho.HEADER, "acme"), QueryEcho.header(query, " tenant "));
        assertEquals("", QueryEcho.value(query, "missing"));
        assertEquals(Map.of(QueryEcho.HEADER, ""), QueryEcho.header(query, "missing"));
        assertEquals(Map.of(), QueryEcho.header(query, " "));
        assertEquals(Map.of(), QueryEcho.header(query, "1tenant"));
        assertEquals(Map.of(), QueryEcho.header(query, "tenant.name"));
        assertEquals(Map.of(QueryEcho.HEADER, ""), QueryEcho.header(null, "tenant"));
        assertNull(QueryEcho.normalize(null));
        assertNull(QueryEcho.normalize(""));
        assertTrue(QueryEcho.header(Map.of(), "tenant").get(QueryEcho.HEADER).isEmpty());
    }
}
