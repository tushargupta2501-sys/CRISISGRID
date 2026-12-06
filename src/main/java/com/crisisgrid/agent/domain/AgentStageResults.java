
package com.crisisgrid.agent.domain;

public record AgentStageResults(
        AgentStageResult intelligence,
        AgentStageResult duplicateDetection,
        AgentStageResult priorityCalculation,
        AgentStageResult dispatchRecommendation
) {}
