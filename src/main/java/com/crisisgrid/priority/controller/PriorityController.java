package com.crisisgrid.priority.controller;

import com.crisisgrid.priority.dto.CalculatePriorityRequest;
import com.crisisgrid.priority.dto.PriorityCalculationResponse;
import com.crisisgrid.priority.service.PriorityCalculationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/priority")
public class PriorityController {

    private final PriorityCalculationService priorityCalculationService;

    public PriorityController(
            PriorityCalculationService priorityCalculationService
    ) {
        this.priorityCalculationService = priorityCalculationService;
    }

    @PostMapping("/calculate")
    public PriorityCalculationResponse calculatePriority(
            @Valid @RequestBody CalculatePriorityRequest request
    ) {
        return priorityCalculationService.calculatePriority(
                request.severity(),
                request.affectedPeople(),
                request.waitingTimeMinutes(),
                request.incidentType(),
                request.infrastructureRisk()
        );
    }
}