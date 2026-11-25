
package com.crisisgrid.incident.service;

import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.incident.domain.IncidentStatus;
import com.crisisgrid.incident.dto.CreateIncidentRequest;
import com.crisisgrid.incident.dto.IncidentResponse;
import com.crisisgrid.incident.dto.UpdateIncidentStatusRequest;
import com.crisisgrid.incident.repository.IncidentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public IncidentService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    // Create and report a new incident
    public IncidentResponse reportIncident(CreateIncidentRequest request) {

        Incident incident = Incident.report(
                request.description(),
                request.type(),
                request.peopleAffected(),
                request.latitude(),
                request.longitude()
        );

        Incident savedIncident = incidentRepository.save(incident);

        return new IncidentResponse(savedIncident);
    }

    // Retrieve all reported incidents
    public List<IncidentResponse> getAllIncidents() {

        return incidentRepository.findAll()
                .stream()
                .map(IncidentResponse::new)
                .toList();
    }

    // Retrieve a particular incident using its UUID
    public IncidentResponse getIncidentById(UUID id) {

        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Incident not found with ID: " + id
                ));

        return new IncidentResponse(incident);
    }

    // Update incident status while enforcing lifecycle transitions
    public IncidentResponse updateIncidentStatus(
            UUID id,
            UpdateIncidentStatusRequest request
    ) {

        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Incident not found with ID: " + id
                ));

        IncidentStatus currentStatus = incident.getStatus();
        IncidentStatus requestedStatus = request.status();

        IncidentStatus nextStatus = switch (currentStatus) {
            case REPORTED -> IncidentStatus.TRIAGED;
            case TRIAGED -> IncidentStatus.ASSIGNING;
            case ASSIGNING -> IncidentStatus.ASSIGNED;
            case ASSIGNED -> IncidentStatus.DISPATCHED;
            case DISPATCHED -> IncidentStatus.EN_ROUTE;
            case EN_ROUTE -> IncidentStatus.ON_SCENE;
            case ON_SCENE -> IncidentStatus.RESOLVED;
            case RESOLVED -> IncidentStatus.CLOSED;
            case CLOSED -> null;
        };

        if (requestedStatus != nextStatus) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid status transition: " + currentStatus
                            + " -> " + requestedStatus
            );
        }

        incident.updateStatus(requestedStatus);

        Incident updatedIncident = incidentRepository.save(incident);

        return new IncidentResponse(updatedIncident);
    }
}
