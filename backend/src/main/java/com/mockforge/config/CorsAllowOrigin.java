package com.mockforge.config;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Decides the {@code Access-Control-Allow-Origin} value from
 * {@code mockforge.cors.allowed-origins}.
 */
public final class CorsAllowOrigin {
    private static final Pattern ORIGIN = Pattern.compile("https?://[A-Za-z0-9._~:-]+");

    private CorsAllowOrigin() {}

    /**
     * A blank value allows any origin. {@code *} cannot be combined with a specific origin.
     * Each specific origin is {@code http} or {@code https} with a host and optional port, and no path.
     */
    public static List<String> parseAllowed(String configured) {
        if (configured == null || configured.isBlank()) {
            return List.of("*");
        }
        LinkedHashSet<String> origins = new LinkedHashSet<>();
        for (String part : configured.split(",")) {
            String origin = part.trim();
            if (origin.isEmpty()) {
                continue;
            }
            if (!"*".equals(origin) && !ORIGIN.matcher(origin).matches()) {
                throw new IllegalArgumentException(
                        "mockforge.cors.allowed-origins entry must be * or an http(s) origin without a path: " + origin);
            }
            origins.add(origin);
        }
        if (origins.isEmpty()) {
            return List.of("*");
        }
        if (origins.contains("*") && origins.size() > 1) {
            throw new IllegalArgumentException("mockforge.cors.allowed-origins cannot mix * with specific origins");
        }
        return List.copyOf(origins);
    }

    public static boolean allowsAny(List<String> allowed) {
        return allowed != null && allowed.contains("*");
    }

    /**
     * @return the header value, or {@code null} when the response must omit {@code Access-Control-Allow-Origin}
     */
    public static String allowOriginHeader(String requestOrigin, List<String> allowed) {
        String origin = requestOrigin == null ? "" : requestOrigin.trim();
        if (allowsAny(allowed)) {
            return origin.isEmpty() ? "*" : origin;
        }
        if (origin.isEmpty() || allowed == null) {
            return null;
        }
        return allowed.contains(origin) ? origin : null;
    }
}
