package com.crisisgrid.priority.service;

import com.crisisgrid.priority.domain.IncidentSeverity;
import org.springframework.stereotype.Service;

@Service
public class SeverityScoringService {

    public int calculateScore(IncidentSeverity severity) {

        return switch (severity) {
            case MINOR -> 5;
            case MODERATE -> 12;
            case MAJOR -> 20;
            case SEVERE -> 25;
            case EXTREME -> 30;
        };
    }
}