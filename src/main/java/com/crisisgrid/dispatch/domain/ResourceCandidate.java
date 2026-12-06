package com.crisisgrid.dispatch.domain;

import com.crisisgrid.resources.domain.Resource;

public record ResourceCandidate(
        Resource resource,
        double distanceKm,
        double estimatedEtaMinutes
) {}