package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.mock.BodyLimit;
import org.junit.jupiter.api.Test;

class BodyLimitTest {
    @Test
    void rejectsOnlyABodyLargerThanAPositiveLimit() {
        assertTrue(BodyLimit.allowed(100, null));
        assertTrue(BodyLimit.allowed(100, 0));
        assertTrue(BodyLimit.allowed(100, -1));
        assertTrue(BodyLimit.allowed(8, 8));
        assertFalse(BodyLimit.allowed(9, 8));
        assertEquals(413, BodyLimit.STATUS);
        assertEquals("{\"error\":\"body_too_large\"}", BodyLimit.BODY);
    }
}
