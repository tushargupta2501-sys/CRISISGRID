
package com.crisisgrid.intelligence.provider;

import com.crisisgrid.intelligence.dto.IncidentIntelligenceRequest;
import com.crisisgrid.intelligence.dto.IncidentIntelligenceResponse;

public interface IncidentIntelligenceProvider {

    IncidentIntelligenceResponse analyzeIncident(
            IncidentIntelligenceRequest request
    );

}
