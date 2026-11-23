package com.mockforge.scenario;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScenarioRepository extends JpaRepository<ScenarioEntity, Long> {
    List<ScenarioEntity> findByProjectIdOrderByPriorityAsc(Long projectId);
    List<ScenarioEntity> findByEndpointIdAndEnabledTrueOrderByPriorityAsc(Long endpointId);
    void deleteByEndpointId(Long endpointId);
}
