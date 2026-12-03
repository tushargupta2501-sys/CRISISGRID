
package com.crisisgrid.intelligence.repository;

import com.crisisgrid.intelligence.domain.IncidentAnalysis;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidentAnalysisRepository {

    IncidentAnalysis save(IncidentAnalysis analysis);

    Optional<IncidentAnalysis> findById(UUID id);

    List<IncidentAnalysis> findByIncidentId(UUID incidentId);
}
