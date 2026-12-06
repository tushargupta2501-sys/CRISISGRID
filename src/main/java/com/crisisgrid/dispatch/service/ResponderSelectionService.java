
package com.crisisgrid.dispatch.service;

import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.responder.domain.Responder;
import com.crisisgrid.responder.domain.ResponderStatus;
import com.crisisgrid.responder.repository.ResponderRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class ResponderSelectionService {

    private final ResponderRepository responderRepository;
    private final ResponderCapabilityService capabilityService;

    public ResponderSelectionService(
            ResponderRepository responderRepository,
            ResponderCapabilityService capabilityService
    ) {
        this.responderRepository = responderRepository;
        this.capabilityService = capabilityService;
    }

    public List<Responder> findSuitableAvailableResponders(
            Incident incident
    ) {
        if (incident.getType() == null) {
            return List.of();
        }

        return responderRepository.findAll()
                .stream()
                .filter(responder ->
                        responder.getStatus() == ResponderStatus.AVAILABLE
                )
                .filter(responder ->
                        capabilityService.isSuitable(
                                incident.getType(),
                                responder.getType()
                        )
                )
                .sorted(
                        Comparator.comparing(
                                Responder::getCreatedAt
                        )
                )
                .toList();
    }
}
