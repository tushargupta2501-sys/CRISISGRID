package com.crisisgrid.priority.service;

import org.springframework.stereotype.Service;

@Service
public class AffectedPeopleScoringService {

    public int calculateScore(int affectedPeople) {

        if (affectedPeople <= 0) {
            return 0;
        }

        if (affectedPeople <= 2) {
            return 5;
        }

        if (affectedPeople <= 5) {
            return 10;
        }

        if (affectedPeople <= 10) {
            return 15;
        }

        return 20;
    }
}