package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
