package com.mockforge.mock;

import java.util.regex.Pattern;

public final class PathMatcher {
    private PathMatcher() {}

    public static boolean matches(String pattern, String actual) {
        if (pattern == null || actual == null) {
            return false;
        }
        String normalizedPattern = normalize(pattern);
        String normalizedActual = normalize(actual);
        StringBuilder sb = new StringBuilder("^");
        for (int i = 0; i < normalizedPattern.length(); i++) {
            char c = normalizedPattern.charAt(i);
            if (c == '{') {
                int end = normalizedPattern.indexOf('}', i);
                if (end > i) {
                    sb.append("[^/]+");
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
        return Pattern.compile(sb.toString()).matcher(normalizedActual).matches();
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
}
