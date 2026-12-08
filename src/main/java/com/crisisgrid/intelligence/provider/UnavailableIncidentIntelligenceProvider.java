package com.crisisgrid.intelligence.provider;

import com.crisisgrid.intelligence.dto.IncidentIntelligenceRequest;
import com.crisisgrid.intelligence.dto.IncidentIntelligenceResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "spring.ai.model.chat",
        havingValue = "none",
        matchIfMissing = true
)
public class UnavailableIncidentIntelligenceProvider
        implements IncidentIntelligenceProvider {

    @Override
    public IncidentIntelligenceResponse analyzeIncident(
            IncidentIntelligenceRequest request
    ) {
        throw new IllegalStateException(
                "Gemini integration is currently disabled."
        );
    }
}