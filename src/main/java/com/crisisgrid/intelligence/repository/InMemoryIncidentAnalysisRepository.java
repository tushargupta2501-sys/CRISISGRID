
package com.crisisgrid.intelligence.repository;

import com.crisisgrid.intelligence.domain.IncidentAnalysis;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryIncidentAnalysisRepository
        implements IncidentAnalysisRepository {

    private final Map<UUID, IncidentAnalysis> analyses =
            new ConcurrentHashMap<>();

    @Override
    public IncidentAnalysis save(IncidentAnalysis analysis) {
        analyses.put(analysis.getId(), analysis);
        return analysis;
    }

    @Override
    public Optional<IncidentAnalysis> findById(UUID id) {
        return Optional.ofNullable(analyses.get(id));
    }

    @Override
    public List<IncidentAnalysis> findByIncidentId(UUID incidentId) {

        return analyses.values()
                .stream()
                .filter(analysis ->
                        analysis.getIncidentId().equals(incidentId)
                )
                .toList();
    }
}
