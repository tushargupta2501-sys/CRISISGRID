
package com.crisisgrid.duplicate.service;

import org.springframework.stereotype.Service;

@Service
public class GeographicSimilarityService {

    private static final double EARTH_RADIUS_KM = 6371.0;

    public double calculateDistance(
            double latitude1,
            double longitude1,
            double latitude2,
            double longitude2
    ) {

        double lat1 = Math.toRadians(latitude1);
        double lat2 = Math.toRadians(latitude2);

        double deltaLatitude = Math.toRadians(latitude2 - latitude1);
        double deltaLongitude = Math.toRadians(longitude2 - longitude1);

        double a = Math.pow(Math.sin(deltaLatitude / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.pow(Math.sin(deltaLongitude / 2), 2);

        double centralAngle = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return EARTH_RADIUS_KM * centralAngle;
    }

    public double calculateSimilarity(
            double distanceKm,
            double maximumDistanceKm
    ) {

        if (distanceKm < 0 || maximumDistanceKm <= 0) {
            throw new IllegalArgumentException(
                    "Distance must be non-negative and maximum distance must be positive."
            );
        }

        if (distanceKm >= maximumDistanceKm) {
            return 0.0;
        }

        return 1.0 - (distanceKm / maximumDistanceKm);
    }
}
