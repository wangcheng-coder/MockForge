package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.mock.PathMatcher;
import org.junit.jupiter.api.Test;

class PathMatcherTest {
    @Test
    void matchesLiteralAndParams() {
        assertTrue(PathMatcher.matches("/pets", "/pets"));
        assertTrue(PathMatcher.matches("/pets/{id}", "/pets/42"));
        assertFalse(PathMatcher.matches("/pets/{id}", "/pets/42/details"));
        assertTrue(PathMatcher.placeholderCount("/pets/search") < PathMatcher.placeholderCount("/pets/{id}"));
    }
}
