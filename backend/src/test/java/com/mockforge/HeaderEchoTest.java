package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.mock.HeaderEcho;
import java.util.Map;
import org.junit.jupiter.api.Test;

class HeaderEchoTest {
    @Test
    void echoesARequestHeaderWithoutRegardToCase() {
        Map<String, String> headers = Map.of("X-Tenant", "acme");
        assertEquals("acme", HeaderEcho.value(headers, "x-tenant"));
        assertEquals(Map.of(HeaderEcho.HEADER, "acme"), HeaderEcho.header(headers, " X-Tenant "));
        assertEquals("", HeaderEcho.value(headers, "X-Missing"));
        assertEquals(Map.of(HeaderEcho.HEADER, ""), HeaderEcho.header(headers, "X-Missing"));
        assertEquals(Map.of(), HeaderEcho.header(headers, " "));
        assertEquals(Map.of(), HeaderEcho.header(headers, "1tenant"));
        assertEquals(Map.of(HeaderEcho.HEADER, ""), HeaderEcho.header(null, "X-Tenant"));
        assertNull(HeaderEcho.normalize(null));
        assertNull(HeaderEcho.normalize(""));
        assertTrue(HeaderEcho.header(Map.of(), "X-Tenant").get(HeaderEcho.HEADER).isEmpty());
    }
}
