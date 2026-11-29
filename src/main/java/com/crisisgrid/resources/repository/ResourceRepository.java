package com.crisisgrid.resources.repository;

import com.crisisgrid.resources.domain.Resource;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResourceRepository {

    Resource save(Resource resource);

    Optional<Resource> findById(UUID id);

    List<Resource> findAll();
}