package com.mockforge.log;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/projects/{projectId}/logs")
public class RequestLogController {
    private final RequestLogRepository repository;

    public RequestLogController(RequestLogRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<RequestLogEntity> list(@PathVariable Long projectId) {
        return repository.findTop100ByProjectIdOrderByCreatedAtDesc(projectId);
    }

    @DeleteMapping
    public Map<String, Integer> purge(@PathVariable Long projectId, @RequestParam String before) {
        Instant cutoff;
        try {
            cutoff = Instant.parse(before);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        List<RequestLogEntity> old = LogRetention.olderThan(repository.findByProjectId(projectId), cutoff);
        if (!old.isEmpty()) {
            repository.deleteAll(old);
        }
        return Map.of("deleted", old.size());
    }
}
