package com.crisisgrid.priority.service;

import com.crisisgrid.priority.domain.InfrastructureRisk;
import org.springframework.stereotype.Service;

@Service
public class InfrastructureRiskScoringService {

    public int calculateScore(InfrastructureRisk risk) {

        return switch (risk) {
            case LOW -> 3;
            case MODERATE -> 7;
            case HIGH -> 11;
            case EXTREME -> 15;
        };
    }
}