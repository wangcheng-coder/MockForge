package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.mock.PathMatcher;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PathMatcherTest {
    @Test
    void matchesLiteralAndParams() {
        assertTrue(PathMatcher.matches("/pets", "/pets"));
        assertTrue(PathMatcher.matches("/pets/{id}", "/pets/42"));
        assertFalse(PathMatcher.matches("/pets/{id}", "/pets/42/details"));
        assertTrue(PathMatcher.placeholderCount("/pets/search") < PathMatcher.placeholderCount("/pets/{id}"));
    }

    @Test
    void capturesNamedPathSegmentsForTemplates() {
        assertEquals(Map.of(), PathMatcher.capture("/pets", "/pets"));
        assertEquals(Map.of("id", "42"), PathMatcher.capture("/pets/{id}", "/pets/42"));
        assertEquals(
                Map.of("shopId", "acme", "orderId", "9"),
                PathMatcher.capture("/shops/{shopId}/orders/{orderId}", "/shops/acme/orders/9"));
        assertEquals(Map.of("name", "a+b.txt"), PathMatcher.capture("/files/{name}", "files/a+b.txt/"));
        assertNull(PathMatcher.capture("/pets/{id}", "/pets/42/details"));
        assertNull(PathMatcher.capture(null, "/pets"));
    }
}
