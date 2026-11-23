package com.mockforge.project;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService service;

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProjectDtos.Response> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ProjectDtos.Response get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public ProjectDtos.Response create(@Valid @RequestBody ProjectDtos.CreateRequest req) {
        return service.create(req);
    }

    @PutMapping("/{id}")
    public ProjectDtos.Response update(@PathVariable Long id, @Valid @RequestBody ProjectDtos.UpdateRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
