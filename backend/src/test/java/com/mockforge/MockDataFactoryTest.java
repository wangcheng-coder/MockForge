package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.openapi.MockDataFactory;
import org.junit.jupiter.api.Test;

class MockDataFactoryTest {
    @Test
    void explicitNullTypeProducesJsonNullEvenInsideAnArray() {
        assertEquals("null", MockDataFactory.fromSchema("{\"type\":\"null\"}"));
        assertEquals("[null]", MockDataFactory.fromSchema("{\"type\":\"array\",\"items\":{\"type\":\"null\"}}"));
    }

    @Test
    void constantKeywordsRetainTheirJsonValueIncludingNull() {
        assertEquals("false", MockDataFactory.fromSchema("{\"type\":\"boolean\",\"const\":false}"));
        assertEquals("{\"kind\":\"invoice\",\"detail\":null}", MockDataFactory.fromSchema(
                "{\"properties\":{\"kind\":{\"const\":\"invoice\"},\"detail\":{\"const\":null}}}"));
    }

    @Test
    void typedDictionariesUseTheirValueSchemaRatherThanPlaceholderFields() {
        assertEquals("{\"key\":true}", MockDataFactory.fromSchema("{\"type\":\"object\",\"additionalProperties\":{\"type\":\"boolean\"}}"));
        assertEquals("{\"key\":[3]}", MockDataFactory.fromSchema("{\"additionalProperties\":{\"type\":\"array\",\"items\":{\"enum\":[3,5]}}}"));
        assertEquals("{\"fixed\":true}", MockDataFactory.fromSchema("{\"properties\":{\"fixed\":{\"type\":\"boolean\"}},\"additionalProperties\":{\"type\":\"integer\"}}"));
    }

    @Test
    void closedObjectSchemasDoNotInventExtraProperties() {
        assertEquals("{}", MockDataFactory.fromSchema("{\"type\":\"object\",\"additionalProperties\":false}"));
        assertEquals("[{}]", MockDataFactory.fromSchema("{\"type\":\"array\",\"items\":{\"properties\":{},\"additionalProperties\":false}}"));
        assertEquals("{\"code\":1}", MockDataFactory.fromSchema("{\"properties\":{\"code\":{\"type\":\"integer\"}},\"additionalProperties\":false}"));
        assertTrue(MockDataFactory.fromSchema("{\"type\":\"object\"}").contains("\"name\""));
    }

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
    void generatesNumbersWithinInclusiveBoundsWithoutIntTruncation() {
        assertEquals("1.125", MockDataFactory.fromSchema("{\"type\":\"number\",\"minimum\":1.125}"));
        assertEquals("3", MockDataFactory.fromSchema("{\"type\":\"integer\",\"minimum\":2.25}"));
        assertEquals("3000000000", MockDataFactory.fromSchema("{\"type\":\"integer\",\"minimum\":3000000000}"));
        assertEquals("-3", MockDataFactory.fromSchema("{\"type\":\"integer\",\"maximum\":-2.25}"));
        assertEquals("1", MockDataFactory.fromSchema("{\"type\":\"integer\",\"maximum\":50}"));
    }

    @Test
    void buildsObjectFromSchema() {
        String json = MockDataFactory.fromSchema("{\"type\":\"object\",\"properties\":{\"id\":{\"type\":\"integer\"},\"name\":{\"type\":\"string\"}}}");
        assertTrue(json.contains("id"));
        assertTrue(json.contains("name"));
    }
}
