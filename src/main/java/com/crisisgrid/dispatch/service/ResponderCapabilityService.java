
package com.crisisgrid.dispatch.service;

import com.crisisgrid.incident.domain.IncidentType;
import com.crisisgrid.responder.domain.ResponderType;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Service
public class ResponderCapabilityService {

    private static final Map<IncidentType, Set<ResponderType>> CAPABILITIES =
            Map.of(
                    IncidentType.MEDICAL,
                    EnumSet.of(
                            ResponderType.PARAMEDIC,
                            ResponderType.DOCTOR,
                            ResponderType.NURSE
                    ),

                    IncidentType.FIRE,
                    EnumSet.of(
                            ResponderType.FIREFIGHTER,
                            ResponderType.EMERGENCY_DRIVER
                    ),

                    IncidentType.ACCIDENT,
                    EnumSet.of(
                            ResponderType.PARAMEDIC,
                            ResponderType.DOCTOR,
                            ResponderType.NURSE,
                            ResponderType.POLICE_OFFICER,
                            ResponderType.EMERGENCY_DRIVER
                    ),

                    IncidentType.FLOOD,
                    EnumSet.of(
                            ResponderType.RESCUE_SPECIALIST,
                            ResponderType.PARAMEDIC
                    ),

                    IncidentType.EARTHQUAKE,
                    EnumSet.of(
                            ResponderType.RESCUE_SPECIALIST,
                            ResponderType.PARAMEDIC,
                            ResponderType.DOCTOR
                    ),

                    IncidentType.SECURITY,
                    EnumSet.of(
                            ResponderType.POLICE_OFFICER
                    )
            );

    public boolean isSuitable(
            IncidentType incidentType,
            ResponderType responderType
    ) {
        return CAPABILITIES
                .getOrDefault(incidentType, Set.of())
                .contains(responderType);
    }

    public Set<ResponderType> getSuitableResponderTypes(
            IncidentType incidentType
    ) {
        return CAPABILITIES.getOrDefault(
                incidentType,
                Set.of()
        );
    }
}
