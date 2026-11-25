
package com.crisisgrid.incident.controller;

import com.crisisgrid.incident.dto.CreateIncidentRequest;
import com.crisisgrid.incident.dto.IncidentResponse;
import com.crisisgrid.incident.dto.UpdateIncidentStatusRequest;
import com.crisisgrid.incident.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentResponse reportIncident(
            @Valid @RequestBody CreateIncidentRequest request
    ) {
        return incidentService.reportIncident(request);
    }

    @GetMapping
    public List<IncidentResponse> getAllIncidents() {
        return incidentService.getAllIncidents();
    }

    @GetMapping("/{id}")
    public IncidentResponse getIncidentById(@PathVariable UUID id) {
        return incidentService.getIncidentById(id);
    }

    @PatchMapping("/{id}/status")
    public IncidentResponse updateIncidentStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateIncidentStatusRequest request
    ) {
        return incidentService.updateIncidentStatus(id, request);
    }
}
