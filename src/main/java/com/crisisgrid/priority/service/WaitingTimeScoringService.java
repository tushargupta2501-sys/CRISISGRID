package com.crisisgrid.priority.service;

import org.springframework.stereotype.Service;

@Service
public class WaitingTimeScoringService {

    public int calculateScore(long waitingTimeMinutes) {

        if (waitingTimeMinutes <= 0) {
            return 0;
        }

        if (waitingTimeMinutes <= 5) {
            return 3;
        }

        if (waitingTimeMinutes <= 15) {
            return 7;
        }

        if (waitingTimeMinutes <= 30) {
            return 11;
        }

        return 15;
    }
}