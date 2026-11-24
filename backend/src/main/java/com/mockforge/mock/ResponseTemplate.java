package com.mockforge.mock;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ResponseTemplate {
    private static final Pattern QUERY = Pattern.compile("\\{\\{request\\.query\\.([A-Za-z0-9_-]+)\\}\\}");

    private ResponseTemplate() {}

    public static String render(String body, String method, String path, Map<String, String[]> query) {
        if (body == null || !body.contains("{{")) {
            return body;
        }
        String rendered = body
                .replace("{{request.method}}", method == null ? "" : method)
                .replace("{{request.path}}", path == null ? "" : path);
        Matcher matcher = QUERY.matcher(rendered);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            String[] values = query == null ? null : query.get(matcher.group(1));
            String value = values == null || values.length == 0 || values[0] == null ? "" : values[0];
            matcher.appendReplacement(out, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(out);
        return out.toString();
    }
}
