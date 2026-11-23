package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mockforge.log.HeaderMasker;
import java.util.Map;
import org.junit.jupiter.api.Test;

class HeaderMaskerTest {
    @Test
    void masksSensitiveHeaders() {
        Map<String, String> masked = HeaderMasker.mask(Map.of(
                "Authorization", "Bearer secret",
                "X-Request-Id", "abc"));
        assertEquals("***", masked.get("Authorization"));
        assertEquals("abc", masked.get("X-Request-Id"));
    }
}
