package com.mockforge.log;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
