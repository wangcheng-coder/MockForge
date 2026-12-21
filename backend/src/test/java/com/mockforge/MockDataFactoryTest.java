package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.openapi.MockDataFactory;
import org.junit.jupiter.api.Test;

class MockDataFactoryTest {
    @Test
    void choosesAnAllowedValueForNonStringEnums() {
        assertEquals("403", MockDataFactory.fromSchema("{\"type\":\"integer\",\"enum\":[403,404]}"));
        assertEquals("false", MockDataFactory.fromSchema("{\"type\":\"boolean\",\"enum\":[false]}"));
        assertEquals("[3]", MockDataFactory.fromSchema("{\"type\":\"array\",\"items\":{\"enum\":[3,5]}}"));
    }

    @Test
    void explicitExamplesAndDefaultsStillTakePriorityOverEnums() {
        assertEquals("2", MockDataFactory.fromSchema("{\"example\":2,\"enum\":[1,2]}"));
        assertEquals("2", MockDataFactory.fromSchema("{\"default\":2,\"enum\":[1,2]}"));
        assertEquals("1", MockDataFactory.fromSchema("{\"type\":\"integer\",\"enum\":[]}"));
    }

    @Test
    void buildsObjectFromSchema() {
        String json = MockDataFactory.fromSchema("{\"type\":\"object\",\"properties\":{\"id\":{\"type\":\"integer\"},\"name\":{\"type\":\"string\"}}}");
        assertTrue(json.contains("id"));
        assertTrue(json.contains("name"));
    }
}
