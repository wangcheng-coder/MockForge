package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.mock.GzipBody;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import org.junit.jupiter.api.Test;

class GzipBodyTest {
    @Test
    void encodesUtf8AndLeavesTheFlagOffUnlessTrue() throws Exception {
        assertFalse(GzipBody.enabled(null));
        assertFalse(GzipBody.enabled(false));
        assertTrue(GzipBody.enabled(true));
        byte[] encoded = GzipBody.encode("{\"ok\":true,\"n\":\"中文\"}");
        assertTrue(encoded.length > 2);
        assertTrue(encoded[0] == (byte) 0x1f && encoded[1] == (byte) 0x8b);
        try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(encoded))) {
            assertArrayEquals("{\"ok\":true,\"n\":\"中文\"}".getBytes(StandardCharsets.UTF_8), in.readAllBytes());
        }
        assertArrayEquals(new byte[0], decode(GzipBody.encode("")));
        assertArrayEquals(new byte[0], decode(GzipBody.encode(null)));
    }

    private static byte[] decode(byte[] encoded) throws Exception {
        try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(encoded))) {
            return in.readAllBytes();
        }
    }
}
