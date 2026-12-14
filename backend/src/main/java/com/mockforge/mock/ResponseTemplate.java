package com.mockforge.mock;

import java.time.Clock;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ResponseTemplate {
    private static final Pattern UUID_TOKEN = Pattern.compile("\\{\\{uuid\\}\\}");
    private static final Pattern RANDOM_INT = Pattern.compile("\\{\\{randomInt\\}\\}");
    private static final Pattern RANDOM_BOOL = Pattern.compile("\\{\\{randomBool\\}\\}");
    private static final Pattern QUERY = Pattern.compile("\\{\\{request\\.query\\.([A-Za-z0-9_-]+)\\}\\}");
    private static final Pattern PATH_VAR = Pattern.compile("\\{\\{path\\.([A-Za-z0-9_-]+)\\}\\}");
    private static final Pattern HEADER = Pattern.compile("\\{\\{request\\.header\\.([A-Za-z0-9_-]+)\\}\\}");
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
        return render(body, method, path, query, pathVars, requestBody, Map.of());
    }

    public static String render(
            String body,
            String method,
            String path,
            Map<String, String[]> query,
            Map<String, String> pathVars,
            String requestBody,
            Map<String, String> headers) {
        return render(body, method, path, query, pathVars, requestBody, headers, Clock.systemUTC());
    }

    public static String render(
            String body,
            String method,
            String path,
            Map<String, String[]> query,
            Map<String, String> pathVars,
            String requestBody,
            Map<String, String> headers,
            Clock clock) {
        return render(body, method, path, query, pathVars, requestBody, headers, clock, null);
    }

    public static String render(
            String body,
            String method,
            String path,
            Map<String, String[]> query,
            Map<String, String> pathVars,
            String requestBody,
            Map<String, String> headers,
            Clock clock,
            Random random) {
        if (body == null || !body.contains("{{")) {
            return body;
        }
        Clock source = clock == null ? Clock.systemUTC() : clock;
        Random numbers = random == null ? new Random() : random;
        String rendered = body.replace("{{now}}", source.instant().toString());
        rendered = replaceRandomInts(rendered, numbers);
        rendered = replaceRandomBools(rendered, numbers);
        rendered = replaceUuids(rendered)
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
        rendered = replace(HEADER, rendered, name -> headerValue(headers, name));
        String rawBody = requestBody == null ? "" : requestBody;
        rendered = rendered.replace("{{request.body}}", rawBody);
        return replace(BODY_PATH, rendered, expr -> JsonBodyPath.read(rawBody, expr.trim()));
    }

    private static String replaceRandomInts(String input, Random random) {
        Matcher matcher = RANDOM_INT.matcher(input);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(out, Integer.toString(random.nextInt(1000)));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    private static String replaceRandomBools(String input, Random random) {
        Matcher matcher = RANDOM_BOOL.matcher(input);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(out, random.nextBoolean() ? "true" : "false");
        }
        matcher.appendTail(out);
        return out.toString();
    }

    private static String replaceUuids(String input) {
        Matcher matcher = UUID_TOKEN.matcher(input);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(out, Matcher.quoteReplacement(UUID.randomUUID().toString()));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    private static String headerValue(Map<String, String> headers, String name) {
        if (headers == null || name == null) {
            return "";
        }
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(name)) {
                return entry.getValue() == null ? "" : entry.getValue();
            }
        }
        return "";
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
