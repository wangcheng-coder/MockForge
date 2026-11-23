package com.mockforge.log;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public final class HeaderMasker {
    private static final Set<String> SENSITIVE = Set.of(
            "authorization", "proxy-authorization", "cookie", "set-cookie",
            "x-api-key", "api-key", "password", "token", "x-auth-token");

    private HeaderMasker() {}

    public static Map<String, String> mask(Map<String, String> headers) {
        Map<String, String> out = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        if (headers == null) {
            return out;
        }
        headers.forEach((k, v) -> {
            String key = k == null ? "" : k;
            if (SENSITIVE.contains(key.toLowerCase(Locale.ROOT))
                    || key.toLowerCase(Locale.ROOT).contains("token")
                    || key.toLowerCase(Locale.ROOT).contains("password")) {
                out.put(key, "***");
            } else {
                out.put(key, v);
            }
        });
        return out;
    }
}
