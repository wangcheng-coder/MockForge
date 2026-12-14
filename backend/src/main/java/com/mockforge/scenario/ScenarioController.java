package com.mockforge.scenario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/projects/{projectId}/scenarios")
public class ScenarioController {
    private final ScenarioRepository repository;

    public ScenarioController(ScenarioRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ScenarioEntity> list(@PathVariable Long projectId) {
        return repository.findByProjectIdOrderByPriorityAsc(projectId);
    }

    @PostMapping
    public ScenarioEntity create(@PathVariable Long projectId, @Valid @RequestBody CreateRequest req) {
        ScenarioEntity e = new ScenarioEntity();
        e.setProjectId(projectId);
        e.setEndpointId(req.endpointId());
        e.setName(req.name());
        e.setPriority(req.priority() == null ? 100 : req.priority());
        e.setStatusCode(req.statusCode() == null ? 200 : req.statusCode());
        e.setDelayMs(req.delayMs() == null ? 0 : req.delayMs());
        e.setResponseHeadersJson(req.responseHeadersJson() == null ? "{\"Content-Type\":\"application/json\"}" : req.responseHeadersJson());
        e.setResponseBodyJson(req.responseBodyJson() == null ? "{}" : req.responseBodyJson());
        e.setEnabled(req.enabled() == null || req.enabled());
        e.setMatchQueryJson(req.matchQueryJson());
        e.setMatchQueryRegexJson(req.matchQueryRegexJson());
        e.setMatchHeadersJson(req.matchHeadersJson());
        e.setStickyCookie(req.stickyCookie());
        e.setRateLimit(req.rateLimit() == null ? 0 : req.rateLimit());
        e.setMaxBodyBytes(req.maxBodyBytes() == null ? 0 : req.maxBodyBytes());
        e.setEchoQuery(blankToNull(req.echoQuery()));
        e.setStickyHeader(blankToNull(req.stickyHeader()));
        e.setGzipBody(Boolean.TRUE.equals(req.gzipBody()));
        e.setEchoHeader(blankToNull(req.echoHeader()));
        return repository.save(e);
    }

    @PutMapping("/{id}")
    public ScenarioEntity update(@PathVariable Long projectId, @PathVariable Long id, @Valid @RequestBody CreateRequest req) {
        ScenarioEntity e = repository.findById(id)
                .filter(s -> s.getProjectId().equals(projectId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        e.setEndpointId(req.endpointId());
        e.setName(req.name());
        e.setPriority(req.priority());
        e.setStatusCode(req.statusCode());
        e.setDelayMs(req.delayMs());
        e.setResponseHeadersJson(req.responseHeadersJson());
        e.setResponseBodyJson(req.responseBodyJson());
        e.setEnabled(req.enabled());
        e.setMatchQueryJson(req.matchQueryJson());
        e.setMatchQueryRegexJson(req.matchQueryRegexJson());
        e.setMatchHeadersJson(req.matchHeadersJson());
        e.setStickyCookie(req.stickyCookie());
        e.setRateLimit(req.rateLimit() == null ? 0 : req.rateLimit());
        e.setMaxBodyBytes(req.maxBodyBytes() == null ? 0 : req.maxBodyBytes());
        e.setEchoQuery(blankToNull(req.echoQuery()));
        e.setStickyHeader(blankToNull(req.stickyHeader()));
        e.setGzipBody(Boolean.TRUE.equals(req.gzipBody()));
        e.setEchoHeader(blankToNull(req.echoHeader()));
        return repository.save(e);
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    public record CreateRequest(
            @NotNull Long endpointId,
            @NotBlank String name,
            Integer priority,
            Integer statusCode,
            Integer delayMs,
            String responseHeadersJson,
            String responseBodyJson,
            Boolean enabled,
            String matchQueryJson,
            String matchQueryRegexJson,
            String matchHeadersJson,
            String stickyCookie,
            Integer rateLimit,
            Integer maxBodyBytes,
            String echoQuery,
            String stickyHeader,
            Boolean gzipBody,
            String echoHeader) {}
}
