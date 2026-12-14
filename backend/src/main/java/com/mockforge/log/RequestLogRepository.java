package com.mockforge.log;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestLogRepository extends JpaRepository<RequestLogEntity, Long> {
    List<RequestLogEntity> findTop100ByProjectIdOrderByCreatedAtDesc(Long projectId);

    List<RequestLogEntity> findByProjectId(Long projectId);
}
