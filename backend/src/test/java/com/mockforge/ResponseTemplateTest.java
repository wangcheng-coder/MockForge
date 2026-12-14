package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.mock.JsonBodyPath;
import com.mockforge.mock.ResponseTemplate;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class ResponseTemplateTest {
    @Test
    void fillsMethodPathAndQueryWithoutEvaluatingOtherText() {
        String body = "{\"method\":\"{{request.method}}\",\"path\":\"{{request.path}}\",\"id\":\"{{request.query.id}}\",\"raw\":\"{{7*7}}\"}";
        String rendered = ResponseTemplate.render(body, "GET", "/pets/1", Map.of("id", new String[] {"42"}));
        assertEquals("{\"method\":\"GET\",\"path\":\"/pets/1\",\"id\":\"42\",\"raw\":\"{{7*7}}\"}", rendered);
    }

    @Test
    void fillsPathVariablesLiterallyAndLeavesUnknownNamesEmpty() {
        String body = "{\"id\":\"{{path.id}}\",\"order\":\"{{path.orderId}}\",\"missing\":\"{{path.missing}}\",\"q\":\"{{request.query.q}}\",\"raw\":\"{{7*7}}\"}";
        String rendered = ResponseTemplate.render(
                body,
                "GET",
                "/pets/a$b\\c/orders/9",
                Map.of("q", new String[] {"open"}),
                Map.of("id", "a$b\\c", "orderId", "9"));
        assertEquals(
                "{\"id\":\"a$b\\c\",\"order\":\"9\",\"missing\":\"\",\"q\":\"open\",\"raw\":\"{{7*7}}\"}",
                rendered);
    }

    @Test
    void fillsRequestBodyJsonPathAndLeavesInvalidPathsEmpty() {
        String json = "{\"user\":{\"name\":\"a$b\\\\c\"},\"items\":[{\"sku\":\"pen\"}],\"note\":null,\"flag\":true,\"n\":7}";
        String body = "{\"name\":\"{{request.body.$.user.name}}\",\"sku\":\"{{request.body.items[0].sku}}\",\"flag\":\"{{request.body.$.flag}}\",\"n\":\"{{request.body.$.n}}\",\"missing\":\"{{request.body.$.user.missing}}\",\"nil\":\"{{request.body.$.note}}\",\"bad\":\"{{request.body.$.items[3].sku}}\",\"raw\":\"{{7*7}}\"}";
        String rendered = ResponseTemplate.render(body, "POST", "/pets", Map.of(), Map.of(), json);
        assertEquals(
                "{\"name\":\"a$b\\c\",\"sku\":\"pen\",\"flag\":\"true\",\"n\":\"7\",\"missing\":\"\",\"nil\":\"\",\"bad\":\"\",\"raw\":\"{{7*7}}\"}",
                rendered);
        assertEquals("", JsonBodyPath.read("not-json", "$.user.name"));
        assertEquals("", JsonBodyPath.read(json, "$.user..name"));
        assertEquals("[{\"sku\":\"pen\"}]", JsonBodyPath.read(json, "$.items"));
    }

    @Test
    void echoesRawRequestBodyWithoutScanningPlaceholdersInsideIt() {
        String json = "{\"q\":\"{{request.query.id}}\"}";
        String rendered = ResponseTemplate.render(
                "{\"body\":{{request.body}},\"id\":\"{{request.query.id}}\"}",
                "POST",
                "/pets",
                Map.of("id", new String[] {"42"}),
                Map.of(),
                json);
        assertEquals("{\"body\":{\"q\":\"{{request.query.id}}\"},\"id\":\"42\"}", rendered);
    }

    @Test
    void fillsRequestHeadersIgnoringNameCaseAndSkipsMissingNames() {
        String body = "{\"tenant\":\"{{request.header.X-Tenant}}\",\"missing\":\"{{request.header.X-Missing}}\",\"raw\":\"{{7*7}}\"}";
        String rendered = ResponseTemplate.render(
                body,
                "GET",
                "/pets",
                Map.of(),
                Map.of(),
                "",
                Map.of("x-tenant", "a$b\\c"));
        assertEquals("{\"tenant\":\"a$b\\c\",\"missing\":\"\",\"raw\":\"{{7*7}}\"}", rendered);
        assertEquals("", ResponseTemplate.render("{{request.header.X-Tenant}}", "GET", "/", Map.of(), Map.of(), "", null));
    }

    @Test
    void doesNotScanHeaderPlaceholdersThatArriveInsideTheRawBody() {
        String json = "{\"q\":\"{{request.header.X-Tenant}}\"}";
        String rendered = ResponseTemplate.render(
                "{\"body\":{{request.body}},\"tenant\":\"{{request.header.X-Tenant}}\"}",
                "POST",
                "/pets",
                Map.of(),
                Map.of(),
                json,
                Map.of("X-Tenant", "acme"));
        assertEquals("{\"body\":{\"q\":\"{{request.header.X-Tenant}}\"},\"tenant\":\"acme\"}", rendered);
    }

    @Test
    void fillsEachUuidAndLeavesCopiedRequestTextUntouched() {
        String rendered = ResponseTemplate.render(
                "{\"a\":\"{{uuid}}\",\"b\":\"{{uuid}}\",\"raw\":\"{{7*7}}\",\"body\":{{request.body}},\"tenant\":\"{{request.header.X-Tenant}}\"}",
                "POST",
                "/pets",
                Map.of(),
                Map.of(),
                "{\"id\":\"{{uuid}}\"}",
                Map.of("X-Tenant", "{{uuid}}"));
        Matcher matcher = Pattern.compile(
                        "\\{\"a\":\"([0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})\","
                                + "\"b\":\"([0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})\","
                                + "\"raw\":\"\\{\\{7\\*7\\}\\}\",\"body\":\\{\"id\":\"\\{\\{uuid\\}\\}\"\\},\"tenant\":\"\\{\\{uuid\\}\\}\"\\}")
                .matcher(rendered);
        assertTrue(matcher.matches());
        assertNotEquals(matcher.group(1), matcher.group(2));
    }

    @Test
    void fillsNowWithOneIsoInstantAndLeavesCopiedRequestTextUntouched() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-14T06:41:00Z"), ZoneOffset.UTC);
        String rendered = ResponseTemplate.render(
                "{\"t\":\"{{now}}\",\"u\":\"{{now}}\",\"body\":{{request.body}},\"h\":\"{{request.header.X-When}}\",\"raw\":\"{{7*7}}\"}",
                "POST",
                "/pets",
                Map.of(),
                Map.of(),
                "{\"t\":\"{{now}}\"}",
                Map.of("X-When", "{{now}}"),
                clock);
        assertEquals(
                "{\"t\":\"2026-12-14T06:41:00Z\",\"u\":\"2026-12-14T06:41:00Z\",\"body\":{\"t\":\"{{now}}\"},\"h\":\"{{now}}\",\"raw\":\"{{7*7}}\"}",
                rendered);
        assertEquals("keep", ResponseTemplate.render("keep", "GET", "/", Map.of(), Map.of(), "{{now}}", Map.of(), clock));
    }

    @Test
    void fillsRandomIntFromZeroThrough999AndLeavesCopiedRequestTextUntouched() {
        Random expected = new Random(1);
        int first = expected.nextInt(1000);
        int second = expected.nextInt(1000);
        Clock clock = Clock.fixed(Instant.parse("2026-12-14T06:41:00Z"), ZoneOffset.UTC);
        String rendered = ResponseTemplate.render(
                "{\"a\":{{randomInt}},\"b\":{{randomInt}},\"body\":{{request.body}},\"h\":\"{{request.header.X-N}}\",\"raw\":\"{{randomInteger}}\"}",
                "POST",
                "/pets",
                Map.of(),
                Map.of(),
                "{\"n\":\"{{randomInt}}\"}",
                Map.of("X-N", "{{randomInt}}"),
                clock,
                new Random(1));
        assertEquals(
                "{\"a\":" + first + ",\"b\":" + second + ",\"body\":{\"n\":\"{{randomInt}}\"},\"h\":\"{{randomInt}}\",\"raw\":\"{{randomInteger}}\"}",
                rendered);
        assertTrue(first >= 0 && first <= 999);
        assertTrue(second >= 0 && second <= 999);
    }

    @Test
    void fillsRandomBoolAndLeavesCopiedRequestTextUntouched() {
        Random expected = new Random(2);
        boolean first = expected.nextBoolean();
        boolean second = expected.nextBoolean();
        Clock clock = Clock.fixed(Instant.parse("2026-12-14T06:41:00Z"), ZoneOffset.UTC);
        String rendered = ResponseTemplate.render(
                "{\"a\":{{randomBool}},\"b\":{{randomBool}},\"body\":{{request.body}},\"h\":\"{{request.header.X-B}}\",\"raw\":\"{{randomBoolean}}\"}",
                "POST",
                "/pets",
                Map.of(),
                Map.of(),
                "{\"b\":\"{{randomBool}}\"}",
                Map.of("X-B", "{{randomBool}}"),
                clock,
                new Random(2));
        assertEquals(
                "{\"a\":" + first + ",\"b\":" + second + ",\"body\":{\"b\":\"{{randomBool}}\"},\"h\":\"{{randomBool}}\",\"raw\":\"{{randomBoolean}}\"}",
                rendered);
    }
}
