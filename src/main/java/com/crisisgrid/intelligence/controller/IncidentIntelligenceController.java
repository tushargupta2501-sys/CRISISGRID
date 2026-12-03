
package com.crisisgrid.intelligence.controller;

import com.crisisgrid.intelligence.domain.IncidentAnalysis;
import com.crisisgrid.intelligence.dto.IncidentAnalysisResponse;
import com.crisisgrid.intelligence.service.IncidentIntelligenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentIntelligenceController {

    private final IncidentIntelligenceService intelligenceService;

    public IncidentIntelligenceController(
            IncidentIntelligenceService intelligenceService
    ) {
        this.intelligenceService = intelligenceService;
    }

    @PostMapping("/{incidentId}/analyze")
    public ResponseEntity<IncidentAnalysisResponse> analyzeIncident(
            @PathVariable UUID incidentId
    ) {

        IncidentAnalysis analysis =
                intelligenceService.analyzeIncident(incidentId);

        return ResponseEntity.ok(
                new IncidentAnalysisResponse(analysis)
        );
    }
}
