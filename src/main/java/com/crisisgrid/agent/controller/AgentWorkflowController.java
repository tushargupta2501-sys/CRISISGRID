
package com.crisisgrid.agent.controller;

import com.crisisgrid.agent.dto.AgentWorkflowRequest;
import com.crisisgrid.agent.dto.EmergencyActionPlanResponse;
import com.crisisgrid.agent.service.AgentWorkflowService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/agent")
public class AgentWorkflowController {

    private final AgentWorkflowService agentWorkflowService;

    public AgentWorkflowController(
            AgentWorkflowService agentWorkflowService
    ) {
        this.agentWorkflowService = agentWorkflowService;
    }

    @PostMapping("/analyze")
    public EmergencyActionPlanResponse analyzeIncident(
            @Valid @RequestBody AgentWorkflowRequest request
    ) {
        return agentWorkflowService.analyzeIncident(
                request.incidentId()
        );
    }
}
