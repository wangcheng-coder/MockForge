package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mockforge.mock.JsonBodyPath;
import com.mockforge.mock.ResponseTemplate;
import java.util.Map;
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
}
