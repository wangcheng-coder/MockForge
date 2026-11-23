package com.mockforge.openapi;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects/{projectId}")
public class OpenApiController {
    private final OpenApiImportService importService;
    private final ApiEndpointRepository endpointRepository;

    public OpenApiController(OpenApiImportService importService, ApiEndpointRepository endpointRepository) {
        this.importService = importService;
        this.endpointRepository = endpointRepository;
    }

    @GetMapping("/apis")
    public List<ApiEndpointEntity> list(@PathVariable Long projectId) {
        return endpointRepository.findByProjectIdOrderByPathAsc(projectId);
    }

    @GetMapping("/apis/{apiId}")
    public ApiEndpointEntity get(@PathVariable Long projectId, @PathVariable Long apiId) {
        return endpointRepository.findById(apiId)
                .filter(e -> e.getProjectId().equals(projectId))
                .orElseThrow();
    }

    @PostMapping("/openapi/preview")
    public OpenApiImportService.ImportPreview preview(@PathVariable Long projectId, @RequestBody ImportBody body) {
        return importService.preview(body.content());
    }

    @PostMapping("/openapi/import")
    public OpenApiImportService.ImportResult apply(@PathVariable Long projectId, @RequestBody ImportBody body) {
        return importService.apply(projectId, body.content(), body.replaceExisting());
    }

    public record ImportBody(@NotBlank String content, boolean replaceExisting) {
        public ImportBody {
            if (content == null) {
                content = "";
            }
        }
    }
}
