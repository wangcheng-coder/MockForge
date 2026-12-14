package com.mockforge.mock;

import java.util.HashMap;
import java.util.Map;

public final class RateLimitGate {
    public static final String BODY = "{\"error\":\"rate_limited\"}";
    private final Map<String, Integer> hits = new HashMap<>();

    public synchronized boolean allow(String key, Integer limit) {
        int max = limit == null ? 0 : limit;
        if (max <= 0 || key == null || key.isBlank()) {
            return true;
        }
        int seen = hits.getOrDefault(key, 0);
        if (seen >= max) {
            return false;
        }
        hits.put(key, seen + 1);
        return true;
    }
}
