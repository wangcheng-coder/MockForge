package com.mockforge.mock;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockforge.log.HeaderMasker;
import com.mockforge.log.RequestLogEntity;
import com.mockforge.log.RequestLogRepository;
import com.mockforge.openapi.ApiEndpointEntity;
import com.mockforge.openapi.ApiEndpointRepository;
import com.mockforge.scenario.ScenarioEntity;
import com.mockforge.scenario.ScenarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MockRuntimeController {
    private final ApiEndpointRepository endpointRepository;
    private final ScenarioRepository scenarioRepository;
    private final RequestLogRepository logRepository;
    private final ObjectMapper objectMapper;
    private final RateLimitGate rateLimits = new RateLimitGate();

    public MockRuntimeController(
            ApiEndpointRepository endpointRepository,
            ScenarioRepository scenarioRepository,
            RequestLogRepository logRepository,
            ObjectMapper objectMapper) {
        this.endpointRepository = endpointRepository;
        this.scenarioRepository = scenarioRepository;
        this.logRepository = logRepository;
        this.objectMapper = objectMapper;
    }

    @RequestMapping("/m/{projectId}/**")
    public ResponseEntity<byte[]> handle(@PathVariable Long projectId, HttpServletRequest request) throws Exception {
        long start = System.currentTimeMillis();
        String method = request.getMethod().toUpperCase();
        // Keep the original raw route for logging and templates, but exclude the
        // servlet context and the project segment as it appeared in the URI.
        String mappedPath = request.getRequestURI().substring(request.getContextPath().length());
        int routeStart = mappedPath.indexOf('/', "/m/".length());
        String path = routeStart < 0 ? "/" : mappedPath.substring(routeStart);

        ApiEndpointEntity matched = null;
        for (ApiEndpointEntity ep : endpointRepository.findByProjectIdAndMethod(projectId, method)) {
            if (!PathMatcher.matches(ep.getPath(), path)) {
                continue;
            }
            if (matched == null || PathMatcher.placeholderCount(ep.getPath()) < PathMatcher.placeholderCount(matched.getPath())) {
                matched = ep;
            }
        }

        Map<String, String> reqHeaders = new HashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            reqHeaders.put(name, request.getHeader(name));
        }

        Map<String, String> pathVars = Map.of();
        ScenarioEntity scenario = null;
        if (matched != null) {
            Map<String, String> captured = PathMatcher.capture(matched.getPath(), path);
            if (captured != null) {
                pathVars = captured;
            }
            List<ScenarioEntity> scenarios = scenarioRepository.findByEndpointIdAndEnabledTrueOrderByPriorityAsc(matched.getId());
            scenario = StickyHeader.prefer(
                    scenarios, reqHeaders, request.getHeader("Cookie"), request.getParameterMap(), objectMapper);
        }

        String requestBody = scenario == null ? "" : readBody(request);
        int status = scenario == null ? 404 : scenario.getStatusCode();
        boolean tooLarge = scenario != null && !BodyLimit.allowed(requestBody.length(), scenario.getMaxBodyBytes());
        boolean rateLimited = !tooLarge && scenario != null
                && !rateLimits.allow(scenario.getId() == null ? null : String.valueOf(scenario.getId()), scenario.getRateLimit());
        boolean blocked = tooLarge || rateLimited;
        if (tooLarge) {
            status = BodyLimit.STATUS;
        } else if (rateLimited) {
            status = 429;
        }
        String body = scenario == null
                ? "{\"error\":\"No matching mock endpoint\",\"method\":\"" + method + "\",\"path\":\"" + path + "\"}"
                : ResponseTemplate.render(
                        scenario.getResponseBodyJson() == null ? "{}" : scenario.getResponseBodyJson(),
                        method,
                        path,
                        request.getParameterMap(),
                        pathVars,
                        requestBody,
                        reqHeaders);
        if (tooLarge) {
            body = BodyLimit.BODY;
        } else if (rateLimited) {
            body = RateLimitGate.BODY;
        }
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_TYPE, "application/json");
        if (scenario != null) {
            String sticky = StickyCookie.setCookie(scenario);
            if (sticky != null) {
                headers.add(HttpHeaders.SET_COOKIE, sticky);
            }
            String stickyHeader = StickyHeader.headerName(scenario);
            if (stickyHeader != null) {
                headers.set(stickyHeader, String.valueOf(scenario.getId()));
            }
        }
        if (scenario != null && scenario.getResponseHeadersJson() != null) {
            Map<String, String> map = objectMapper.readValue(scenario.getResponseHeadersJson(), new TypeReference<>() {});
            map.forEach(headers::set);
        }
        if (scenario != null) {
            QueryEcho.header(request.getParameterMap(), scenario.getEchoQuery()).forEach(headers::set);
            HeaderEcho.header(reqHeaders, scenario.getEchoHeader()).forEach(headers::set);
        }
        if (scenario != null && !blocked && scenario.getDelayMs() != null && scenario.getDelayMs() > 0) {
            Thread.sleep(Math.min(scenario.getDelayMs(), 10000));
        }

        RequestLogEntity log = new RequestLogEntity();
        log.setProjectId(projectId);
        log.setMethod(method);
        log.setPath(path);
        log.setStatusCode(status);
        log.setMatchedScenarioId(scenario == null ? null : scenario.getId());
        log.setDurationMs(System.currentTimeMillis() - start);
        log.setRequestHeadersJson(objectMapper.writeValueAsString(HeaderMasker.mask(reqHeaders)));
        log.setCreatedAt(Instant.now());
        logRepository.save(log);

        byte[] payload = body.getBytes(StandardCharsets.UTF_8);
        if (scenario != null && GzipBody.enabled(scenario.getGzipBody()) && !blocked) {
            payload = GzipBody.encode(body);
            headers.set(HttpHeaders.CONTENT_ENCODING, GzipBody.ENCODING);
        }
        return ResponseEntity.status(status).headers(headers).body(payload);
    }

    static String readBody(HttpServletRequest request) throws IOException {
        byte[] bytes = request.getInputStream().readAllBytes();
        if (bytes.length == 0) {
            return "";
        }
        Charset charset = StandardCharsets.UTF_8;
        String encoding = request.getCharacterEncoding();
        if (encoding != null && !encoding.isBlank()) {
            try {
                charset = Charset.forName(encoding);
            } catch (Exception ex) {
                charset = StandardCharsets.UTF_8;
            }
        }
        return new String(bytes, charset);
    }
}
