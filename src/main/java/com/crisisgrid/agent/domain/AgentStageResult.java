
package com.crisisgrid.agent.domain;

public record AgentStageResult(
        String stageName,
        AgentStageStatus status,
        String message
) {}
