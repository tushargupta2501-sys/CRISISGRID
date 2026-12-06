package com.crisisgrid.dispatch.service;

import org.springframework.stereotype.Service;

@Service
public class EtaCalculationService {

    public double calculateEtaMinutes(
            double distanceKm,
            double averageSpeedKmh
    ) {
        if (distanceKm < 0) {
            throw new IllegalArgumentException(
                    "Distance cannot be negative."
            );
        }

        if (averageSpeedKmh <= 0) {
            throw new IllegalArgumentException(
                    "Average speed must be greater than zero."
            );
        }

        return (distanceKm / averageSpeedKmh) * 60;
    }
}