package com.crisisgrid.priority.service;

import com.crisisgrid.incident.domain.IncidentType;
import org.springframework.stereotype.Service;

@Service
public class IncidentTypeScoringService {

    public int calculateScore(IncidentType incidentType) {

        return switch (incidentType) {
            case MEDICAL -> 15;
            case ACCIDENT -> 12;
            case FIRE -> 20;
            case FLOOD -> 18;
            case EARTHQUAKE -> 20;
            case SECURITY -> 15;
        };
    }
}