package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockforge.openapi.ApiEndpointRepository;
import com.mockforge.openapi.OpenApiImportService;
import com.mockforge.project.ProjectRepository;
import com.mockforge.project.ProjectService;
import com.mockforge.scenario.ScenarioRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class OpenApiImportServiceTest {
    @Test
    void previewsJsonOpenApi() {
        OpenApiImportService service = new OpenApiImportService(
                new ObjectMapper(),
                Mockito.mock(ApiEndpointRepository.class),
                Mockito.mock(ScenarioRepository.class),
                new ProjectService(Mockito.mock(ProjectRepository.class)));
        String json = """
                {
                  "openapi": "3.0.3",
                  "info": { "title": "Demo", "version": "1.0.0" },
                  "paths": {
                    "/pets": {
                      "get": {
                        "responses": {
                          "200": {
                            "description": "ok",
                            "content": {
                              "application/json": {
                                "example": [{ "id": 1 }]
                              }
                            }
                          }
                        }
                      }
                    }
                  }
                }
                """;
        var preview = service.preview(json);
        assertEquals(1, preview.endpoints().size());
        assertEquals("GET", preview.endpoints().get(0).method());
        assertFalse(preview.openapiVersion().isBlank());
    }
    private OpenApiImportService.ImportPreview previewResponses(String responses) {
        var service = new OpenApiImportService(new ObjectMapper(), Mockito.mock(ApiEndpointRepository.class),
                Mockito.mock(ScenarioRepository.class), new ProjectService(Mockito.mock(ProjectRepository.class)));
        return service.preview("{\"openapi\":\"3.0.3\",\"paths\":{\"/job\":{\"post\":{\"responses\":" + responses + "}}}}");
    }

    @Test
    void prefersAnExplicitSuccessAndKeepsTheMatchingExample() {
        var ep = previewResponses("""
                {"400":{}, "2XX":{}, "202":{"content":{"application/json":{"example":"accepted"}}}}
                """).endpoints().get(0);
        assertEquals(202, ep.defaultStatus());
        assertEquals("\"accepted\"", ep.exampleJson());
    }

    @Test
    void selectsFirstInlineValueWithoutResolvingExternalExamples() {
        var endpoint = previewResponses("""
                {"200":{"content":{"application/json":{"examples":{
                    "linked":{"externalValue":"urn:example"},
                    "firstInline":{"value":false},
                    "later":{"value":3}
                }}}}}
                """).endpoints().get(0);
        assertEquals("false", endpoint.exampleJson());
    }

    @Test
    void responseClassProducesAValidRepresentativeStatus() {
        assertEquals(400, previewResponses("{\"4XX\":{}}").endpoints().get(0).defaultStatus());
        assertEquals(200, previewResponses("{\"default\":{}}").endpoints().get(0).defaultStatus());
    }
}
