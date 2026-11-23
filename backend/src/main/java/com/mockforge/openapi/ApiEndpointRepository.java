package com.mockforge.openapi;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiEndpointRepository extends JpaRepository<ApiEndpointEntity, Long> {
    List<ApiEndpointEntity> findByProjectIdOrderByPathAsc(Long projectId);
    List<ApiEndpointEntity> findByProjectIdAndMethod(Long projectId, String method);
}
