package com.mockforge.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class ProjectDtos {
    private ProjectDtos() {}

    public record CreateRequest(
            @NotBlank @Size(max = 200) String name,
            @Size(max = 2000) String description) {}

    public record UpdateRequest(
            @NotBlank @Size(max = 200) String name,
            @Size(max = 2000) String description) {}

    public record Response(Long id, String name, String description, Instant createdAt, Instant updatedAt) {
        static Response from(ProjectEntity e) {
            return new Response(e.getId(), e.getName(), e.getDescription(), e.getCreatedAt(), e.getUpdatedAt());
        }
    }
}
