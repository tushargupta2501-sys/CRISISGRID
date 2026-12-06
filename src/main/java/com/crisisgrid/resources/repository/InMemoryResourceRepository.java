
package com.crisisgrid.resources.repository;

import com.crisisgrid.resources.domain.Resource;
import com.crisisgrid.resources.domain.ResourceStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Repository
public class InMemoryResourceRepository implements ResourceRepository {

    private final Map<UUID, Resource> resources = new ConcurrentHashMap<>();

    @Override
    public Resource save(Resource resource) {
        resources.put(resource.getId(), resource);
        return resource;
    }

    @Override
    public Optional<Resource> findById(UUID id) {
        return Optional.ofNullable(resources.get(id));
    }

    @Override
    public List<Resource> findAll() {
        return List.copyOf(resources.values());
    }

    @Override
    public boolean reserveIfAvailable(UUID id) {
        return updateStatusIfCurrent(
                id,
                ResourceStatus.AVAILABLE,
                ResourceStatus.RESERVED
        );
    }

    @Override
    public boolean updateStatusIfCurrent(
            UUID id,
            ResourceStatus expectedStatus,
            ResourceStatus newStatus
    ) {
        AtomicBoolean updated = new AtomicBoolean(false);

        resources.computeIfPresent(id, (resourceId, resource) -> {

            if (resource.getStatus() == expectedStatus) {
                resource.updateStatus(newStatus);
                updated.set(true);
            }

            return resource;
        });

        return updated.get();
    }
}
