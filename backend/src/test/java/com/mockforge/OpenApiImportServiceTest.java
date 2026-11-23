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
}
