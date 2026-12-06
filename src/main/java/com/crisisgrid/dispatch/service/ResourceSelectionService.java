package com.crisisgrid.dispatch.service;

import com.crisisgrid.dispatch.domain.ResourceCandidate;
import com.crisisgrid.incident.domain.Incident;
import com.crisisgrid.resources.domain.Resource;
import com.crisisgrid.resources.domain.ResourceStatus;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class ResourceSelectionService {

    private final ResourceCapabilityService capabilityService;
    private final GeographicDistanceService distanceService;
    private final EtaCalculationService etaService;

    public ResourceSelectionService(
            ResourceCapabilityService capabilityService,
            GeographicDistanceService distanceService,
            EtaCalculationService etaService
    ) {
        this.capabilityService = capabilityService;
        this.distanceService = distanceService;
        this.etaService = etaService;
    }

    public List<ResourceCandidate> rankAvailableResources(
            Incident incident,
            List<Resource> resources,
            double averageSpeedKmh
    ) {
        if (incident.getLatitude() == null
                || incident.getLongitude() == null) {
            return List.of();
        }

        if (incident.getType() == null) {
            return List.of();
        }

        if (averageSpeedKmh <= 0
                || !Double.isFinite(averageSpeedKmh)) {
            throw new IllegalArgumentException(
                    "Average speed must be a positive finite value."
            );
        }

        return resources.stream()
                .filter(resource ->
                        resource.getStatus() == ResourceStatus.AVAILABLE
                )
                .filter(resource ->
                        capabilityService.isSuitable(
                                incident.getType(),
                                resource.getType()
                        )
                )
                .map(resource -> {
                    double distance = distanceService.calculateDistanceKm(
                            incident.getLatitude(),
                            incident.getLongitude(),
                            resource.getLatitude(),
                            resource.getLongitude()
                    );

                    double eta = etaService.calculateEtaMinutes(
                            distance,
                            averageSpeedKmh
                    );

                    return new ResourceCandidate(
                            resource,
                            distance,
                            eta
                    );
                })
                .sorted(
                        Comparator.comparingDouble(
                                ResourceCandidate::estimatedEtaMinutes
                        )
                )
                .toList();
    }
}