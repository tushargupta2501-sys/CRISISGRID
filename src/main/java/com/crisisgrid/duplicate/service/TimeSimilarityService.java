
package com.crisisgrid.duplicate.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class TimeSimilarityService {

    private static final long MAXIMUM_TIME_WINDOW_MINUTES = 60;

    public double calculateSimilarity(
            Instant firstReportedAt,
            Instant secondReportedAt
    ) {

        if (firstReportedAt == null || secondReportedAt == null) {
            return 0.0;
        }

        long differenceMinutes = Math.abs(
                Duration.between(firstReportedAt, secondReportedAt)
                        .toMinutes()
        );

        if (differenceMinutes >= MAXIMUM_TIME_WINDOW_MINUTES) {
            return 0.0;
        }

        return 1.0 - (
                (double) differenceMinutes
                        / MAXIMUM_TIME_WINDOW_MINUTES
        );
    }
}
