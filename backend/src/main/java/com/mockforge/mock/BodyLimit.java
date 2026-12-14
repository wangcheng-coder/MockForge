package com.mockforge.mock;

public final class BodyLimit {
    public static final int STATUS = 413;
    public static final String BODY = "{\"error\":\"body_too_large\"}";

    private BodyLimit() {}

    public static boolean allowed(int size, Integer max) {
        int limit = max == null ? 0 : max;
        if (limit <= 0) {
            return true;
        }
        return size <= limit;
    }
}
