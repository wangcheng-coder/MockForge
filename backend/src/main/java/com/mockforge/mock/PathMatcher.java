package com.mockforge.mock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PathMatcher {
    private PathMatcher() {}

    public static boolean matches(String pattern, String actual) {
        return capture(pattern, actual) != null;
    }

    /**
     * Names inside {@code {braces}} mapped to the request path segments.
     * Returns null when the path does not match. A matching path with no placeholders returns an empty map.
     */
    public static Map<String, String> capture(String pattern, String actual) {
        if (pattern == null || actual == null) {
            return null;
        }
        Compiled compiled = compile(normalize(pattern));
        Matcher matcher = compiled.pattern.matcher(normalize(actual));
        if (!matcher.matches()) {
            return null;
        }
        Map<String, String> values = new LinkedHashMap<>();
        for (int i = 0; i < compiled.names.size(); i++) {
            values.put(compiled.names.get(i), matcher.group(i + 1));
        }
        return values;
    }

    public static int placeholderCount(String pattern) {
        if (pattern == null) {
            return Integer.MAX_VALUE;
        }
        int count = 0;
        for (int i = 0; i < pattern.length(); i++) {
            if (pattern.charAt(i) == '{') {
                count++;
            }
        }
        return count;
    }

    private static Compiled compile(String normalizedPattern) {
        List<String> names = new ArrayList<>();
        StringBuilder sb = new StringBuilder("^");
        for (int i = 0; i < normalizedPattern.length(); i++) {
            char c = normalizedPattern.charAt(i);
            if (c == '{') {
                int end = normalizedPattern.indexOf('}', i);
                if (end > i) {
                    names.add(normalizedPattern.substring(i + 1, end));
                    sb.append("([^/]+)");
                    i = end;
                    continue;
                }
            }
            if (".+*?^$()[]\\|".indexOf(c) >= 0) {
                sb.append('\\');
            }
            sb.append(c);
        }
        sb.append('$');
        return new Compiled(Pattern.compile(sb.toString()), Collections.unmodifiableList(names));
    }

    private static String normalize(String path) {
        if (path.isEmpty()) {
            return "/";
        }
        String p = path.startsWith("/") ? path : "/" + path;
        if (p.length() > 1 && p.endsWith("/")) {
            return p.substring(0, p.length() - 1);
        }
        return p;
    }

    private record Compiled(Pattern pattern, List<String> names) {}
}
