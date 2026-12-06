package com.crisisgrid.dispatch.service;

import com.crisisgrid.incident.domain.IncidentType;
import com.crisisgrid.resources.domain.ResourceType;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Service
public class ResourceCapabilityService {

    private static final Map<IncidentType, Set<ResourceType>> CAPABILITIES =
            Map.of(
                    IncidentType.FIRE,
                    EnumSet.of(
                            ResourceType.FIRE_TRUCK,
                            ResourceType.FIREFIGHTER
                    ),

                    IncidentType.MEDICAL,
                    EnumSet.of(
                            ResourceType.AMBULANCE,
                            ResourceType.MEDICAL_TEAM
                    ),

                    IncidentType.ACCIDENT,
                    EnumSet.of(
                            ResourceType.AMBULANCE,
                            ResourceType.POLICE_VEHICLE,
                            ResourceType.MEDICAL_TEAM
                    ),

                    IncidentType.FLOOD,
                    EnumSet.of(
                            ResourceType.RESCUE_TEAM
                    ),

                    IncidentType.EARTHQUAKE,
                    EnumSet.of(
                            ResourceType.RESCUE_TEAM,
                            ResourceType.MEDICAL_TEAM,
                            ResourceType.AMBULANCE
                    ),

                    IncidentType.SECURITY,
                    EnumSet.of(
                            ResourceType.POLICE_VEHICLE,
                            ResourceType.POLICE_OFFICER
                    )
            );

    public boolean isSuitable(
            IncidentType incidentType,
            ResourceType resourceType
    ) {
        return CAPABILITIES
                .getOrDefault(incidentType, Set.of())
                .contains(resourceType);
    }

    public Set<ResourceType> getSuitableResourceTypes(
            IncidentType incidentType
    ) {
        return CAPABILITIES.getOrDefault(
                incidentType,
                Set.of()
        );
    }
}