package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.config.CorsAllowOrigin;
import java.util.List;
import org.junit.jupiter.api.Test;

class CorsAllowOriginTest {
    @Test
    void blankConfigAllowsAnyOriginAndReflectsTheRequest() {
        assertEquals(List.of("*"), CorsAllowOrigin.parseAllowed(null));
        assertEquals(List.of("*"), CorsAllowOrigin.parseAllowed("  "));
        assertEquals(List.of("*"), CorsAllowOrigin.parseAllowed(" * "));
        assertTrue(CorsAllowOrigin.allowsAny(CorsAllowOrigin.parseAllowed("*")));
        List<String> any = List.of("*");
        assertEquals("http://localhost:5173", CorsAllowOrigin.allowOriginHeader("http://localhost:5173", any));
        assertEquals("*", CorsAllowOrigin.allowOriginHeader(null, any));
        assertEquals("*", CorsAllowOrigin.allowOriginHeader("  ", any));
    }

    @Test
    void specificOriginsAreEchoedOnlyWhenTheRequestMatches() {
        List<String> allowed = CorsAllowOrigin.parseAllowed(
                " https://app.example.com, http://localhost:5173 ,https://app.example.com ");
        assertEquals(List.of("https://app.example.com", "http://localhost:5173"), allowed);
        assertFalse(CorsAllowOrigin.allowsAny(allowed));
        assertEquals(
                "http://localhost:5173",
                CorsAllowOrigin.allowOriginHeader("  http://localhost:5173  ", allowed));
        assertNull(CorsAllowOrigin.allowOriginHeader("https://evil.example", allowed));
        assertNull(CorsAllowOrigin.allowOriginHeader(null, allowed));
        assertNull(CorsAllowOrigin.allowOriginHeader("http://localhost:5173/extra", allowed));
    }

    @Test
    void rejectsAPathAndAWildcardMixedWithAnOrigin() {
        assertThrows(IllegalArgumentException.class, () -> CorsAllowOrigin.parseAllowed("http://localhost:5173/"));
        assertThrows(IllegalArgumentException.class, () -> CorsAllowOrigin.parseAllowed("localhost:5173"));
        assertThrows(
                IllegalArgumentException.class,
                () -> CorsAllowOrigin.parseAllowed("*, http://localhost:5173"));
    }
}
