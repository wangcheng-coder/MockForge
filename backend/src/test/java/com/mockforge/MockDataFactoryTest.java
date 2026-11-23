package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.openapi.MockDataFactory;
import org.junit.jupiter.api.Test;

class MockDataFactoryTest {
    @Test
    void buildsObjectFromSchema() {
        String json = MockDataFactory.fromSchema("{\"type\":\"object\",\"properties\":{\"id\":{\"type\":\"integer\"},\"name\":{\"type\":\"string\"}}}");
        assertTrue(json.contains("id"));
        assertTrue(json.contains("name"));
    }
}
