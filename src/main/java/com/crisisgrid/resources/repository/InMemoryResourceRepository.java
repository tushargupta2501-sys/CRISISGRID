package com.crisisgrid.resources.repository;

import com.crisisgrid.resources.domain.Resource;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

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
}