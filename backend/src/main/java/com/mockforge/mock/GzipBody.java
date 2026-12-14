package com.mockforge.mock;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

public final class GzipBody {
    public static final String ENCODING = "gzip";

    private GzipBody() {}

    public static boolean enabled(Boolean flag) {
        return Boolean.TRUE.equals(flag);
    }

    public static byte[] encode(String body) {
        byte[] raw = (body == null ? "" : body).getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(out)) {
            gzip.write(raw);
        } catch (IOException ex) {
            throw new IllegalStateException("gzip failed", ex);
        }
        return out.toByteArray();
    }
}
