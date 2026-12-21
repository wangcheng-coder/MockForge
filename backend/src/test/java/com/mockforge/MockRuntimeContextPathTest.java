package com.mockforge;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockforge.log.RequestLogRepository;
import com.mockforge.mock.MockRuntimeController;
import com.mockforge.openapi.ApiEndpointEntity;
import com.mockforge.openapi.ApiEndpointRepository;
import com.mockforge.scenario.ScenarioEntity;
import com.mockforge.scenario.ScenarioRepository;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MockRuntimeContextPathTest {
    @ParameterizedTest
    @CsvSource({"413", "429"})
    void configuredResponseUsesScenarioBodyEvenForErrorStatuses(int configured) throws Exception {
        var endpoints = mock(ApiEndpointRepository.class);
        var scenarios = mock(ScenarioRepository.class);
        var logs = mock(RequestLogRepository.class);
        var endpoint = new ApiEndpointEntity();
        endpoint.setPath("/example");
        endpoint.setId(3L);
        when(endpoints.findByProjectIdAndMethod(7L, "GET")).thenReturn(List.of(endpoint));
        var scenario = new ScenarioEntity();
        scenario.setId(2L);
        scenario.setStatusCode(configured);
        scenario.setRateLimit(1);
        scenario.setResponseBodyJson("{\"custom\":\"{{request.path}}\"}");
        when(scenarios.findByEndpointIdAndEnabledTrueOrderByPriorityAsc(3L)).thenReturn(List.of(scenario));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new MockRuntimeController(endpoints, scenarios, logs, new ObjectMapper())).build();
        mvc.perform(get("/m/7/example"))
                .andExpect(status().is(configured))
                .andExpect(jsonPath("$.custom").value("/example"));
        mvc.perform(get("/m/7/example"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value("rate_limited"));
    }

    @ParameterizedTest
    @CsvSource({"'',/m/7/pets/42", "/preview,/preview/m/7/pets/42",
            "/preview,/preview/m/007/pets/42"})
    void matchingTemplatesAndLogsUseTheMockRouteOnly(String context, String uri) throws Exception {
        var endpoints = mock(ApiEndpointRepository.class);
        var scenarios = mock(ScenarioRepository.class);
        var logs = mock(RequestLogRepository.class);
        var endpoint = new ApiEndpointEntity();
        endpoint.setPath("/pets/{id}");
        endpoint.setId(3L);
        when(endpoints.findByProjectIdAndMethod(7L, "GET")).thenReturn(List.of(endpoint));
        var scenario = new ScenarioEntity();
        scenario.setId(2L);
        scenario.setResponseBodyJson("{\"id\":\"{{path.id}}\",\"path\":\"{{request.path}}\"}");
        when(scenarios.findByEndpointIdAndEnabledTrueOrderByPriorityAsc(3L)).thenReturn(List.of(scenario));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                new MockRuntimeController(endpoints, scenarios, logs, new ObjectMapper())).build();
        mvc.perform(get(uri).contextPath(context))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("42"))
                .andExpect(jsonPath("$.path").value("/pets/42"));
        verify(logs).save(argThat(log -> "/pets/42".equals(log.getPath())));
    }
}