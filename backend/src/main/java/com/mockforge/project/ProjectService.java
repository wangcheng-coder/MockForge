package com.mockforge.project;

import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProjectService {
    private final ProjectRepository repository;

    public ProjectService(ProjectRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProjectDtos.Response> list() {
        return repository.findAll().stream().map(ProjectDtos.Response::from).toList();
    }

    @Transactional(readOnly = true)
    public ProjectDtos.Response get(Long id) {
        return ProjectDtos.Response.from(require(id));
    }

    @Transactional
    public ProjectDtos.Response create(ProjectDtos.CreateRequest req) {
        Instant now = Instant.now();
        ProjectEntity e = new ProjectEntity();
        e.setName(req.name().trim());
        e.setDescription(req.description());
        e.setCreatedAt(now);
        e.setUpdatedAt(now);
        return ProjectDtos.Response.from(repository.save(e));
    }

    @Transactional
    public ProjectDtos.Response update(Long id, ProjectDtos.UpdateRequest req) {
        ProjectEntity e = require(id);
        e.setName(req.name().trim());
        e.setDescription(req.description());
        e.setUpdatedAt(Instant.now());
        return ProjectDtos.Response.from(repository.save(e));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "project not found");
        }
        repository.deleteById(id);
    }

    public ProjectEntity require(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "project not found"));
    }
}
