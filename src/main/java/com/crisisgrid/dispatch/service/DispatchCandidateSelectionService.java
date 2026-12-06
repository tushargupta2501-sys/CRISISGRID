
package com.crisisgrid.dispatch.service;

import com.crisisgrid.dispatch.domain.DispatchCandidate;
import com.crisisgrid.dispatch.domain.ResourceCandidate;
import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.resources.domain.Resource;
import com.crisisgrid.responder.domain.Responder;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class DispatchCandidateSelectionService {

    private final ResourceSelectionService resourceSelectionService;
    private final ResponderSelectionService responderSelectionService;

    public DispatchCandidateSelectionService(
            ResourceSelectionService resourceSelectionService,
            ResponderSelectionService responderSelectionService
    ) {
        this.resourceSelectionService = resourceSelectionService;
        this.responderSelectionService = responderSelectionService;
    }

    public List<DispatchCandidate> findDispatchCandidates(
            Incident incident,
            List<Resource> resources,
            double averageSpeedKmh
    ) {
        List<ResourceCandidate> resourceCandidates =
                resourceSelectionService.rankAvailableResources(
                        incident,
                        resources,
                        averageSpeedKmh
                );

        List<Responder> responders =
                responderSelectionService.findSuitableAvailableResponders(
                        incident
                );

        if (resourceCandidates.isEmpty() || responders.isEmpty()) {
            return List.of();
        }

        return resourceCandidates.stream()
                .flatMap(resourceCandidate ->
                        responders.stream()
                                .map(responder ->
                                        new DispatchCandidate(
                                                resourceCandidate,
                                                responder
                                        )
                                )
                )
                .sorted(
                        Comparator.comparingDouble(candidate ->
                                candidate.resourceCandidate()
                                        .estimatedEtaMinutes()
                        )
                )
                .toList();
    }
}
