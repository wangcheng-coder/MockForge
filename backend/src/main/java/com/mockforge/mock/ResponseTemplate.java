package com.mockforge.mock;

import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ResponseTemplate {
    private static final Pattern QUERY = Pattern.compile("\\{\\{request\\.query\\.([A-Za-z0-9_-]+)\\}\\}");
    private static final Pattern PATH_VAR = Pattern.compile("\\{\\{path\\.([A-Za-z0-9_-]+)\\}\\}");
    private static final Pattern BODY_PATH = Pattern.compile("\\{\\{request\\.body\\.([^}]+)\\}\\}");

    private ResponseTemplate() {}

    public static String render(String body, String method, String path, Map<String, String[]> query) {
        return render(body, method, path, query, Map.of());
    }

    public static String render(
            String body, String method, String path, Map<String, String[]> query, Map<String, String> pathVars) {
        return render(body, method, path, query, pathVars, null);
    }

    public static String render(
            String body,
            String method,
            String path,
            Map<String, String[]> query,
            Map<String, String> pathVars,
            String requestBody) {
        if (body == null || !body.contains("{{")) {
            return body;
        }
        String rendered = body
                .replace("{{request.method}}", method == null ? "" : method)
                .replace("{{request.path}}", path == null ? "" : path);
        rendered = replace(QUERY, rendered, name -> {
            String[] values = query == null ? null : query.get(name);
            return values == null || values.length == 0 || values[0] == null ? "" : values[0];
        });
        rendered = replace(PATH_VAR, rendered, name -> {
            if (pathVars == null) {
                return "";
            }
            String value = pathVars.get(name);
            return value == null ? "" : value;
        });
        String rawBody = requestBody == null ? "" : requestBody;
        rendered = rendered.replace("{{request.body}}", rawBody);
        return replace(BODY_PATH, rendered, expr -> JsonBodyPath.read(rawBody, expr.trim()));
    }

    private static String replace(Pattern pattern, String input, Function<String, String> values) {
        Matcher matcher = pattern.matcher(input);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(out, Matcher.quoteReplacement(values.apply(matcher.group(1))));
        }
        matcher.appendTail(out);
        return out.toString();
    }
}
