
package com.crisisgrid.intelligence.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataIncidentAnalysisRepository
        extends JpaRepository<IncidentAnalysisJpaEntity, UUID> {

    List<IncidentAnalysisJpaEntity> findByIncidentId(UUID incidentId);
}
